// LLM generated code: verify the Gradle server consumer resolves and bundles Makio MeshLine.
import test from 'node:test';
import assert from 'node:assert/strict';
import {existsSync, readFileSync} from 'node:fs';
import {createRequire} from 'node:module';
import path from 'node:path';
import {fileURLToPath} from 'node:url';

const projectRoot = fileURLToPath(new URL('../../', import.meta.url));
const consumerPackage = path.join(
  projectRoot,
  'build',
  'js',
  'packages',
  'visionforge-visionforge-threejs-visionforge-threejs-server',
  'package.json',
);
const bundle = path.join(
  projectRoot,
  'visionforge-threejs',
  'visionforge-threejs-server',
  'build',
  'kotlin-webpack',
  'js',
  'productionExecutable',
  'js',
  'visionforge-three.js',
);

test('Gradle server consumer resolves and bundles Makio MeshLine', () => {
  assert.ok(existsSync(consumerPackage), 'Build the Three.js server consumer before running this check');
  assert.ok(existsSync(bundle), 'Build the Three.js server consumer before running this check');

  const dependencies = JSON.parse(readFileSync(consumerPackage, 'utf8')).dependencies;
  assert.equal(dependencies['makio-meshline'], '1.4.0');
  assert.equal(dependencies.three, '0.187.0');

  const requireFromConsumer = createRequire(consumerPackage);
  const makioPackage = requireFromConsumer.resolve('makio-meshline/package.json');
  assert.equal(JSON.parse(readFileSync(makioPackage, 'utf8')).version, '1.4.0');
  assert.equal(readFileSync(bundle, 'utf8').includes('webpackMissingModule'), false);
});