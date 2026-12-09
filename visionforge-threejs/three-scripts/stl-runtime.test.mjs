// LLM generated code: check the current Three.js STL loader with native requests and header dictionaries.
import test from 'node:test';
import assert from 'node:assert/strict';
import {STLLoader} from '../docs/node_modules/three/examples/jsm/loaders/STLLoader.js';

test('STLLoader loads ASCII STL with default and custom request headers', async () => {
  const originalFetch = globalThis.fetch;
  const originalProgressEvent = globalThis.ProgressEvent;
  if (!originalProgressEvent) {
    globalThis.ProgressEvent = class ProgressEvent extends Event {
      constructor(type, options) {
        super(type);
        Object.assign(this, options);
      }
    };
  }
  const seen = [];
  globalThis.fetch = (request) => {
    seen.push(request.headers);
    return originalFetch(request);
  };
  const stl = 'solid test\nfacet normal 0 0 1\nouter loop\nvertex 0 0 0\nvertex 1 0 0\nvertex 0 1 0\nendloop\nendfacet\nendsolid test';
  try {
    for (const [loader, suffix] of [[new STLLoader(), 'default'], [new STLLoader(), 'custom']]) {
      if (suffix === 'custom') loader.requestHeader = { 'X-Test': 'present' };
      const url = `data:text/plain,${encodeURIComponent(stl)}#${suffix}`;
      const geometry = await new Promise((resolve, reject) => loader.load(url, resolve, undefined, reject));
      assert.equal(geometry.getAttribute('position').count, 3);
    }
    assert.deepEqual([...seen[0].entries()], []);
    assert.equal(seen[1].get('X-Test'), 'present');
  } finally {
    globalThis.fetch = originalFetch;
    if (!originalProgressEvent) delete globalThis.ProgressEvent;
  }
});