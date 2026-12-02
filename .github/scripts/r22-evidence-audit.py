"""Evidence completeness and duplicate-file diagnostics; not reference parity certification."""
import csv, hashlib, itertools, pathlib, sys
root=pathlib.Path(sys.argv[1])
groups={}
for orientation in ('portrait','landscape'):
    home=[p for p in (root/'r19-visual').glob('*.png') if p.stem.endswith('-'+orientation) and not any(k in p.stem for k in ('-Lite','-Premium','-Custom'))]
    watch=list((root/'r21-watch').glob('*-'+orientation+'.png'))
    for name,items in [('home',home),('player',watch),('settings',list((root/'r22-details').glob('*-'+orientation+'-settings.png'))),('downloads',list((root/'r22-details').glob('*-'+orientation+'-downloads.png')))]:
        assert len(items)==17,(name,orientation,len(items))
        groups[(name,orientation)]=sorted(items)
rows=[]
for (screen,orientation),paths in groups.items():
    digests={p:hashlib.sha256(p.read_bytes()).hexdigest() for p in paths}
    for a,b in itertools.combinations(paths,2):
        rows.append((screen,orientation,a.name,b.name,digests[a]==digests[b]))
assert len(rows)==1088,len(rows)
with (root/'r22-pairwise-evidence.csv').open('w',newline='') as f:
    w=csv.writer(f);w.writerow(['screen','orientation','theme_a','theme_b','identical_png_bytes']);w.writerows(rows)
print('R22 evidence: 150 captures; 1088 exact-file pair checks; identical file pairs:',sum(row[-1] for row in rows))
print('No structural/perceptual calibration or external reference screenshots supplied; no full parity certification.')
