// Lanzador de selenium-side-runner compatible con rutas de Windows que contienen espacios.
// El runner construye el comando de Jest con `shell: true` y sin comillas; este envoltorio
// cita el ejecutable y los argumentos antes de delegar en el binario oficial.
const cp = require('child_process');

const realSpawn = cp.spawn;
cp.spawn = (cmd, args, options) => {
  if (options && options.shell && typeof cmd === 'string' && cmd.startsWith('node ') && cmd.includes('jest')) {
    const bin = cmd.slice('node '.length);
    const quoted = `"${process.execPath}" "${bin}"`;
    const quotedArgs = (args || []).map((arg) => `"${String(arg).replace(/"/g, '\\"')}"`);
    return realSpawn(quoted, quotedArgs, options);
  }
  return realSpawn(cmd, args, options);
};

require('selenium-side-runner/dist/bin.js');
