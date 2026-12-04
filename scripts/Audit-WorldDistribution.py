"""Read-only audit of packaged structure placement and biome-spawn metadata.

Candidates are not runtime frequencies: configs, datapacks, exclusions and code
can override them. Never opens a save or changes an installed mod.
"""
from pathlib import Path
from collections import Counter
import json, zipfile, re

def parse_json(source):
    # Preserve quoted strings (including URL //); remove only Java-style comments.
    source = re.sub(r'"(?:\\.|[^"\\])*"|//[^\r\n]*|/\*[\s\S]*?\*/',
        lambda m: m.group(0) if m.group(0).startswith('"') else ' ', source)
    return json.loads(source)

root = Path(__file__).resolve().parents[1]
instance = Path.home()/'.minecraftx/instances/Drakomanico DEV - Moderno'
rows, errors = [], []
for jar in sorted((instance/'mods').glob('*.jar')):
    sets, modifiers = [], []
    with zipfile.ZipFile(jar) as archive:
        for name in archive.namelist():
            structure = '/worldgen/structure_set/' in name
            modifier = '/forge/biome_modifier/' in name
            if not name.startswith('data/') or not name.endswith('.json') or not (structure or modifier):
                continue
            try:
                data = parse_json(archive.read(name).decode('utf-8-sig'))
            except Exception as ex:
                errors.append({'jar':jar.name, 'file':name, 'error':str(ex)})
                continue
            if structure:
                p = data.get('placement', {})
                sets.append({'file':name, 'structures':data.get('structures', []), 'placement':p})
            else:
                modifiers.append({'file':name, 'type':data.get('type'), 'biomes':data.get('biomes'),
                    'spawners':data.get('spawners'), 'dimensions':data.get('dimensions')})
    if sets or modifiers:
        rows.append({'jar':jar.name, 'structureSets':sets, 'biomeModifiers':modifiers})
config = instance/'options.txt'
options = {line.split(':',1)[0]:line.split(':',1)[1] for line in config.read_text().splitlines()
    if ':' in line and line.split(':',1)[0] in {'renderDistance','simulationDistance','enableVsync','maxFps','fullscreen','graphicsMode','particles','entityDistanceScaling'}}
report = {'scope':'Packaged metadata, not effective runtime registries or a benchmark',
    'jarCount':len(list((instance/'mods').glob('*.jar'))), 'currentClientOptions':options,
    'worldgenChangesApplied':False, 'dimensionChangesApplied':False, 'flightFps':'NOT MEASURED',
    'limitations':['No code-driven spawn audit', 'Not effective merged datapack/config registries',
        'Structure sets can replace vanilla sets; counts are not summed spawn rates',
        'Biome overlap/exclusion/terrain adaptation not converted into FPS estimates'],
    'artifacts':rows, 'parseErrors':errors}
target=root/'reports/world-distribution-audit.local.json'
target.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({'jars':report['jarCount'], 'structureSets':sum(len(r['structureSets']) for r in rows),
    'biomeModifiers':sum(len(r['biomeModifiers']) for r in rows), 'parseErrors':len(errors),
    'options':options, 'perJar':[{'jar':r['jar'], 'sets':len(r['structureSets']),
        'spawnModifiers':sum(1 for m in r['biomeModifiers'] if m.get('spawners')),
        'randomSpreadSpacings':dict(Counter(str(s['placement'].get('spacing')) for s in r['structureSets']
            if s['placement'].get('type')=='minecraft:random_spread'))} for r in rows]},ensure_ascii=False))
