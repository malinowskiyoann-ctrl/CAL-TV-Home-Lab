"""Navigateur mDNS minimal (stdlib uniquement), lecture seule.

Envoie des requêtes PTR pour les services Android TV / Cast / ADB sur le
réseau local et affiche les réponses (nom d'instance, IP, port, TXT).
Usage : python -I tools/discovery/mdns_browse.py [secondes]
Aucune donnée n'est envoyée hors du réseau local (multicast 224.0.0.251).
"""
import socket
import struct
import sys
import time

SERVICES = [
    "_googlecast._tcp.local",
    "_androidtvremote2._tcp.local",
    "_adb._tcp.local",
    "_adb-tls-connect._tcp.local",
    "_adb-tls-pairing._tcp.local",
    "_airplay._tcp.local",
    "_mitv._tcp.local",
]


def encode_name(name):
    out = b""
    for part in name.strip(".").split("."):
        out += bytes([len(part)]) + part.encode()
    return out + b"\x00"


def build_query(names):
    header = struct.pack("!HHHHHH", 0, 0, len(names), 0, 0, 0)
    body = b"".join(encode_name(n) + struct.pack("!HH", 12, 0x8001) for n in names)  # PTR, QU
    return header + body


def read_name(data, off):
    labels, jumped, end = [], False, off
    while True:
        ln = data[off]
        if ln == 0:
            off += 1
            break
        if ln & 0xC0 == 0xC0:
            ptr = ((ln & 0x3F) << 8) | data[off + 1]
            if not jumped:
                end = off + 2
            jumped, off = True, ptr
            continue
        labels.append(data[off + 1: off + 1 + ln].decode("utf-8", "replace"))
        off += 1 + ln
    return ".".join(labels), (end if jumped else off)


def parse(data, src):
    qd, an, ns, ar = struct.unpack("!HHHH", data[4:12])
    off = 12
    for _ in range(qd):
        _, off = read_name(data, off)
        off += 4
    recs = []
    for _ in range(an + ns + ar):
        name, off = read_name(data, off)
        rtype, _, _, rdlen = struct.unpack("!HHIH", data[off: off + 10])
        off += 10
        rd = data[off: off + rdlen]
        if rtype == 12:
            val = read_name(data, off)[0]
        elif rtype == 33:
            val = "port=%d target=%s" % (struct.unpack("!H", rd[4:6])[0], read_name(data, off + 6)[0])
        elif rtype == 1:
            val = socket.inet_ntoa(rd)
        elif rtype == 16:
            items, i = [], 0
            while i < len(rd):
                l = rd[i]
                items.append(rd[i + 1: i + 1 + l].decode("utf-8", "replace"))
                i += 1 + l
            val = items
        else:
            val = None
        if val is not None:
            recs.append((src, {12: "PTR", 33: "SRV", 1: "A", 16: "TXT"}[rtype], name, val))
        off += rdlen
    return recs


def main():
    duration = float(sys.argv[1]) if len(sys.argv) > 1 else 4.0
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM, socket.IPPROTO_UDP)
    s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    s.bind(("", 0))
    s.settimeout(0.5)
    s.sendto(build_query(SERVICES), ("224.0.0.251", 5353))
    seen = set()
    t0 = time.time()
    while time.time() - t0 < duration:
        try:
            data, (ip, _) = s.recvfrom(9000)
        except socket.timeout:
            continue
        try:
            for r in parse(data, ip):
                key = repr(r)
                if key not in seen:
                    seen.add(key)
                    print("%-15s %-4s %s -> %s" % r)
        except Exception as exc:  # paquet inattendu : on l'ignore
            print("# paquet non analysé de %s: %s" % (ip, exc))


if __name__ == "__main__":
    main()
