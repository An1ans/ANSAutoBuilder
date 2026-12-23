from pathlib import Path
import zipfile, sys, os, tempfile, subprocess, hashlib, datetime

os.chdir(Path(__file__).resolve().parent)
dst = Path('dist')
dst.mkdir(exist_ok=True)
lib = Path('src/main/resources/ans-library.zip')
res_root = Path('src/main/resources')

temp = tempfile.TemporaryDirectory()
classes = Path(temp.name)
sources = [s.strip() for s in Path('patches.txt').read_text(encoding='utf-8').splitlines() if s.strip()]

for group in [False, True]:
    files = [f for f in sources if f.endswith('/GuiStyledControl.java') == group]
    if not files:
        continue
    subprocess.run(
        [os.getenv('JAVAC', 'javac'), '-proc:none', '-encoding', 'UTF-8', '-cp', os.environ['ANS_CP'] + os.pathsep + sys.argv[1], '-d', str(classes)] + files,
        check=True
    )

changes = {
    p.relative_to(classes).as_posix(): p.read_bytes()
    for p in classes.rglob('*.class')
    if not any(n in p.name for n in ['$BagScreen', '$CreativeBag', '$PlayerBag'])
    and not p.name.startswith('Viewport3DRenderer')
}
assert all(b[:4] == b'\xca\xfe\xba\xbe' and b[6:8] == b'\x00\x34' for b in changes.values())
print('updated classes', len(changes))

# Watermark / Build ID (default uses owner tag An1ans56; override with ANS_BUILD_ID env var)
built_at = datetime.datetime.utcnow().strftime('%Y-%m-%dT%H:%M:%SZ')
build_id = os.getenv('ANS_BUILD_ID', '').strip()
if not build_id:
    short_hash = hashlib.sha256((built_at + ':An1ans56:pfp-project.com').encode('utf-8')).hexdigest()[:8]
    build_id = f'An1ans56-{short_hash}'

# Extra resource files to always include (icon badge, license)
extra_res = [
    'assets/ansautobuilder/textures/gui/ans_banana_badge.png',
    'LICENSE.txt',
]

proguard_jar = os.getenv('PROGUARD_JAR', 'tools/proguard.jar')
use_proguard = Path(proguard_jar).is_file() and Path('proguard.cfg').is_file()

checksums = []

with zipfile.ZipFile(sys.argv[1]) as base:
    names = base.namelist()
    for side in ['client', 'server', 'universal']:
        mod_ver = os.getenv('ANS_MOD_VERSION', '1.1.5-beta')
        target = dst / (f'ansautobuilder-{mod_ver}-universal.jar' if side == 'universal' else f'ansautobuilder-{side}.jar')
        raw_target = dst / f'.raw-{side}.jar' if use_proguard else target
        with zipfile.ZipFile(raw_target, 'w', zipfile.ZIP_DEFLATED) as jar:
            manifest = (
                'Manifest-Version: 1.0\r\n'
                'Implementation-Version: 1.1.5-beta\r\n'
                f'ANS-Distribution: {side}\r\n'
                f'ANS-Build-Id: {build_id}\r\n'
                'ANS-Owner: An1ans\r\n'
                'ANS-License: All Rights Reserved - pfp-project.com only\r\n\r\n'
            )
            jar.writestr('META-INF/MANIFEST.MF', manifest)
            if side != 'universal':
                jar.writestr(f'ans-{side}-only', side)

            build_meta = (
                f'buildId={build_id}\n'
                'owner=An1ans\n'
                'project=pfp-project.com\n'
                'license=All Rights Reserved\n'
                f'side={side}\n'
                f'builtAt={built_at}\n'
            )
            jar.writestr('assets/ansautobuilder/build.meta', build_meta.encode('utf-8'))

            written = {'META-INF/MANIFEST.MF', 'assets/ansautobuilder/build.meta'}
            if side != 'universal':
                written.add(f'ans-{side}-only')

            for name in names:
                if name in changes or name in written:
                    continue
                if side == 'client' and name == 'assets/ansautobuilder/license.pub':
                    continue
                if side == 'server' and name.startswith(('ans_author_presets/', 'assets/ans_ai_studio/licensed/', 'assets/ansautobuilder/textures/')):
                    continue
                res_file = res_root / name
                data = res_file.read_bytes() if res_file.is_file() else base.read(name)
                if name == 'mcmod.info':
                    data = data.replace(b'5.3.0-beta', mod_ver.encode('utf-8'))
                jar.writestr(name, data)
                written.add(name)

            for er in extra_res:
                if side == 'server' and er.startswith('assets/ansautobuilder/textures/'):
                    continue
                res_file = res_root / er
                if er not in written and res_file.is_file():
                    jar.writestr(er, res_file.read_bytes())
                    written.add(er)

            for name, data in changes.items():
                if name not in written:
                    jar.writestr(name, data)
                    written.add(name)

            if side != 'server' and lib.is_file():
                jar.write(lib, 'ans-library.zip')

        if use_proguard:
            cp_libs = os.environ['ANS_CP']
            subprocess.run([
                'java', '-jar', proguard_jar, '@proguard.cfg',
                '-injars', str(raw_target),
                '-outjars', str(target),
                '-libraryjars', cp_libs,
            ], check=True)
            raw_target.unlink(missing_ok=True)
            print(f'obfuscated {side} with ProGuard')

        with zipfile.ZipFile(target) as check:
            assert check.testzip() is None and len(set(check.namelist())) == len(check.namelist())
            assert set(n for n in names if n.endswith('.class')).issubset(check.namelist())
            sha = hashlib.sha256(target.read_bytes()).hexdigest()
            checksums.append(f'{sha}  {target.name}')
            print(side, target.stat().st_size, len(check.namelist()), f'sha256={sha[:16]}...')

(dst / 'SHA256SUMS.txt').write_text('\n'.join(checksums) + '\n', encoding='utf-8')
print(f'buildId={build_id}')
print('wrote dist/SHA256SUMS.txt')
