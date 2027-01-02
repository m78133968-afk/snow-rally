# Собирает игру со всеми библиотеками в один HTML-файл (для Android)
import pathlib, sys
game = pathlib.Path(__file__).resolve().parent.parent / 'game'
html = (game / 'index.html').read_text(encoding='utf-8')
for name in ('three.min.js', 'Reflector.js', 'supabase.js'):
    tag = f'<script src="lib/{name}"></script>'
    assert tag in html, name
    js = (game / 'lib' / name).read_text(encoding='utf-8').replace('</script', '<\\/script')
    html = html.replace(tag, '<script>\n' + js + '\n</script>')
out = pathlib.Path(sys.argv[1])
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text(html, encoding='utf-8')
