const cp = require('child_process');
const child = cp.spawn('java', ['-Duser.language=en', '-Dfile.encoding=UTF-8', '-version']);
let out = '';
child.stderr.on('data', function(d) { out += d.toString(); });
child.on('close', function() {
  const m = /version "([0-9]+)/.exec(out);
  console.log('Java version detected by Node:', m ? m[1] : 'NOT FOUND');
  console.log('Full output:', out.trim());
});

