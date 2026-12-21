// LLM generated code: smoke-test Makio MeshLine geometry, styling, and CPU raycasting in Node.
import test from 'node:test';
import assert from 'node:assert/strict';
import {MeshLine} from '../docs/node_modules/makio-meshline/index.js';
import {ClippingGroup, Plane, Vector3} from '../docs/node_modules/three/build/three.webgpu.js';

test('builds a styled, raycastable thick polyline', () => {
  const line = new MeshLine()
    .lines(new Float32Array([0, 0, 0, 1, 1, 0, 2, 0, 0]))
    .lineWidth(0.25)
    .color(0x123456)
    .build();

  try {
    assert.ok(line.geometry.getAttribute('position').count > 0);
    assert.equal(line.material.isMeshLineNodeMaterial, true);
    assert.equal(line.material.color.value.getHex(), 0x123456);
    assert.equal(line.material.lineWidth.value, 0.25);
    assert.equal(typeof line.raycast, 'function');

    line.lineWidth(0.5).color(0xffffff);
    assert.equal(line.material.lineWidth.value, 0.5);
    assert.equal(line.material.color.value.getHex(), 0xffffff);
  } finally {
    line.dispose();
  }
});

test('accepts disconnected two-point edge lines in one mesh', () => {
  const line = new MeshLine()
    .lines([new Float32Array([0, 0, 0, 1, 0, 0]), new Float32Array([10, 0, 0, 11, 0, 0])])
    .lineWidth(1)
    .color(0xffffff)
    .build();

  try {
    assert.ok(line.geometry.getAttribute('position').count > 0);
    assert.equal(line.material.isMeshLineNodeMaterial, true);
  } finally {
    line.dispose();
  }
});

test('stores world-space clipping planes on a ClippingGroup', () => {
  const clippingGroup = new ClippingGroup();
  const clippingPlane = new Plane(new Vector3(1, 0, 0), 0);

  clippingGroup.clippingPlanes = [clippingPlane];

  assert.equal(clippingGroup.isClippingGroup, true);
  assert.equal(clippingGroup.clippingPlanes[0], clippingPlane);
});