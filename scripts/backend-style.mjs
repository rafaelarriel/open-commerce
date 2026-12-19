import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const goals = {
  check: ['spotless:check', 'checkstyle:check'],
  format: ['spotless:apply'],
};
const selected = goals[process.argv[2]];
if (!selected) {
  console.error('Expected check or format');
  process.exit(1);
}
const command = process.platform === 'win32' ? 'cmd.exe' : 'sh';
const args = process.platform === 'win32' ? ['/d', '/c', 'mvnw.cmd', ...selected] : ['mvnw', ...selected];
const result = spawnSync(command, args, {
  cwd: fileURLToPath(new URL('../backend/', import.meta.url)),
  stdio: 'inherit',
});
if (result.error) console.error(result.error.message);
process.exit(result.status ?? 1);
