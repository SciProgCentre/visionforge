// LLM generated code: fixture tests for Kotlin API extraction and upstream-surface comparison.
import test from 'node:test';
import assert from 'node:assert/strict';
import {compareSurface, parseKotlinFile} from '../docs/api-tooling.mjs';

test('extracts external declarations and class members with module and JS names', () => {
  const fixture = `
@file:JsModule("three/examples/jsm/controls/OrbitControls.js")
package three.external.controls

external class OrbitControls {
    constructor(camera: Camera, element: Element)
    @JsName("getPolarAngle")
    fun polarAngle(): Double
    var enabled: Boolean
    var annotated: Number // Remove this trailing comment from the indexed signature.
    interface Keys { var LEFT: Int }
    companion object { val DEFAULT: Int }
}

external interface ControlEvent { val type: String }
`;
  const declarations = parseKotlinFile(fixture, 'three/external/controls/Fixture.kt');
  assert.equal(declarations.length, 2);
  assert.equal(declarations[0].module, 'three/examples/jsm/controls/OrbitControls.js');
  assert.deepEqual(declarations[0].members.map(({ exportName, scope }) => [exportName, scope]), [
    ['constructor', 'instance'],
    ['getPolarAngle', 'instance'],
    ['enabled', 'instance'],
    ['annotated', 'instance'],
    ['Keys', 'instance'],
    ['DEFAULT', 'static'],
  ]);
  assert.equal(declarations[0].members[1].exportName, 'getPolarAngle');
  assert.equal(declarations[0].members[3].signature, 'var annotated: Number');
  assert.equal(declarations[0].members[4].members[0].exportName, 'LEFT');
  assert.equal(declarations[1].kind, 'interface');
});

test('preserves declarations without bodies and extracts Windows line endings', () => {
  const fixture = [
    '@file:JsModule("three")',
    'package three',
    '/*',
    'external class CommentedOut {',
    '} */',
    'external class Empty',
    'external class HasBody(val size: Int) {',
    '    /*',
    '    fun commentedOut(): Unit',
    '    */',
    '    var label: String // comment',
    '}',
  ].join('\r\n');
  const [empty, withBody] = parseKotlinFile(fixture, 'src/Fixture.kt');
  assert.deepEqual(empty.members, []);
  assert.equal(withBody.signature, 'external class HasBody(val size: Int)');
  assert.equal(withBody.members.length, 1);
  assert.equal(withBody.members[0].signature, 'var label: String');
});

test('treats type-only interfaces separately and identifies missing and uncovered runtime names', () => {
  const declarations = [
    { kind: 'class', exportName: 'OrbitControls' },
    { kind: 'interface', exportName: 'ControlEvent' },
    { kind: 'object', exportName: 'RemovedHelper' },
  ];
  const result = compareSurface(
    declarations,
    new Set(['OrbitControls', 'ExtraHelper']),
    new Set(['OrbitControls', 'ExtraHelper']),
  );
  assert.deepEqual(result.missingRuntime.map(({ exportName }) => exportName), ['RemovedHelper']);
  assert.deepEqual(result.missingTypes.map(({ exportName }) => exportName), ['RemovedHelper']);
  assert.deepEqual(result.unwrappedRuntime, ['ExtraHelper']);
  assert.deepEqual(result.unwrappedTypes, ['ExtraHelper']);
});