import { rm } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';

// Only remove known generated artifacts; keep databases, toolchains and dependencies.
const artifacts = [
  '../backend/target',
  '../frontend/dist',
  '../frontend/tsconfig.tsbuildinfo',
  '../build/generated-spring-modulith',
];

for (const artifact of artifacts) {
  await rm(fileURLToPath(new URL(artifact, import.meta.url)), { recursive: true, force: true });
  console.log(`Cleaned ${artifact.slice(3)}`);
}
