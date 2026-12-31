const { app, BrowserWindow, Menu } = require('electron');
const path = require('path');

if (!app.requestSingleInstanceLock()) app.quit();
let win;
function create() {
  win = new BrowserWindow({
    width: 1280, height: 800, minWidth: 720, minHeight: 560,
    title: 'Снежное ралли', backgroundColor: '#08121f', show: false,
    icon: path.join(__dirname, 'build', 'icon.png'),
    webPreferences: { contextIsolation: true, nodeIntegration: false, sandbox: true }
  });
  win.once('ready-to-show', () => { win.maximize(); win.show(); });
  win.loadFile(path.join(__dirname, 'game', 'index.html'));
  // F11 — на весь экран
  win.webContents.on('before-input-event', (e, key) => {
    if (key.type === 'keyDown' && key.key === 'F11') { win.setFullScreen(!win.isFullScreen()); e.preventDefault(); }
  });
  // игра не должна уходить на чужие страницы
  win.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  win.webContents.on('will-navigate', e => e.preventDefault());
}
app.whenReady().then(() => { Menu.setApplicationMenu(null); create(); });
app.on('second-instance', () => { if (win) { win.restore(); win.focus(); } });
app.on('activate', () => { if (!BrowserWindow.getAllWindows().length) create(); });
app.on('window-all-closed', () => app.quit());
