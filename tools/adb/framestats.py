"""Décompose `dumpsys gfxinfo <pkg> framestats` : temps UI, RenderThread et GPU (médianes, ms)."""
import statistics, sys
rows=[]; hdr=None
for line in sys.stdin:
    line=line.strip()
    if line.startswith('Flags,'): hdr=line.rstrip(',').split(','); continue
    if hdr and line and line[0].isdigit() and ',' in line:
        v=line.rstrip(',').split(',')
        if len(v)>=len(hdr): rows.append(dict(zip(hdr,map(int,v[:len(hdr)]))))
rows=[r for r in rows if r['Flags']==0]
def med(f): return round(statistics.median([f(r)/1e6 for r in rows]),1) if rows else None
print('frames',len(rows))
print('UI (input+anim+layout+draw)', med(lambda r:r['SyncQueued']-r['HandleInputStart']))
print('RenderThread (sync+issue)', med(lambda r:r['SwapBuffers']-r['SyncStart']))
print('  dont IssueDraw', med(lambda r:r['SwapBuffers']-r['IssueDrawCommandsStart']))
print('GPU/swap (FrameCompleted-SwapBuffers)', med(lambda r:r['FrameCompleted']-r['SwapBuffers']))
print('Total', med(lambda r:r['FrameCompleted']-r['IntendedVsync']))
