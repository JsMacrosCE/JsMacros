import assert from 'node:assert/strict'
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { test } from 'node:test'
import { loadApiSnapshots } from './api-snapshots.ts'
import { routeExists, selectedVersion, versionLink } from './theme/target-selector.ts'

function writeSnapshot(root: string, minecraftVersion: string, version = '2.4.0') {
  const dir = path.join(root, minecraftVersion)
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(path.join(dir, 'index.md'), '# API')
  fs.writeFileSync(path.join(dir, 'sidebar-data.json'), JSON.stringify({
    version, minecraftVersion, libraries: [], classes: [], events: []
  }))
}

test('discovers one snapshot per Minecraft target and ignores the legacy mixed-version tree', () => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'jsmacros-snapshots-'))
  try {
    for (const mc of ['26.1.2', '1.21.11', '1.21.8']) writeSnapshot(root, mc)
    // A pre-refactor release directory has no sidebar-data.json at its root,
    // so it is legacy content rather than a Minecraft target.
    const legacy = path.join(root, '2.0.0', '26.1.2')
    fs.mkdirSync(legacy, { recursive: true })
    fs.writeFileSync(path.join(legacy, 'index.md'), '# API')
    fs.writeFileSync(path.join(legacy, 'sidebar-data.json'), JSON.stringify({
      version: '2.0.0', minecraftVersion: '26.1.2', libraries: [], classes: [], events: []
    }))

    const snapshots = loadApiSnapshots(root)
    assert.deepEqual(snapshots.map(s => s.minecraftVersion), ['1.21.8', '1.21.11', '26.1.2'])
    assert.deepEqual(snapshots.map(s => s.prefix), ['/1.21.8', '/1.21.11', '/26.1.2'])
    assert.equal(snapshots[0].version, '2.4.0')

    fs.writeFileSync(path.join(root, '26.1.2', 'sidebar-data.json'), JSON.stringify({
      version: '2.4.0', minecraftVersion: '1.21.8', libraries: [], classes: [], events: []
    }))
    assert.throws(() => loadApiSnapshots(root), /metadata does not match/)
  } finally {
    fs.rmSync(root, { recursive: true, force: true })
  }
})

test('an ungenerated site has no invented API target', () => {
  assert.deepEqual(loadApiSnapshots('/this-path-does-not-exist/jsmacros'), [])
})

test('selector shows the current Minecraft target on overview and nested pages', () => {
  const items = [
    { text: '1.21.8', link: '/1.21.8/' },
    { text: '26.1.2', link: '/26.1.2/' },
    { text: '1.21.11', link: '/1.21.11/' }
  ]
  assert.equal(selectedVersion('1.21.8/index.md', items, '26.1.2'), '1.21.8')
  assert.equal(selectedVersion('26.1.2/classes/Client.md', items, '26.1.2'), '26.1.2')
  assert.equal(selectedVersion('1.21.11/events/Tick.md', items, '26.1.2'), '1.21.11')
  assert.equal(selectedVersion('index.md', items, '26.1.2'), '26.1.2')
  assert.equal(selectedVersion('1.21.80/index.md', items, '26.1.2'), '26.1.2')
})

test('target links keep the same page and fall back to the target overview', () => {
  const items = [
    { text: '1.21.11', link: '/1.21.11/' },
    { text: '26.3', link: '/26.3/' }
  ]
  const helper = '1.21.11/classes/com/jsmacrosce/jsmacros/client/api/helper/world/entity/specialized/mob/AbstractPiglinEntityHelper.md'
  const helperRoute = '/26.3/classes/com/jsmacrosce/jsmacros/client/api/helper/world/entity/specialized/mob/AbstractPiglinEntityHelper'

  assert.equal(versionLink(helper, items, '/26.3/'), helperRoute)
  assert.equal(versionLink('1.21.11/index.md', items, '/26.3/'), '/26.3/')
  assert.equal(versionLink('1.21.11/classes.md', items, '/26.3/'), '/26.3/classes')
  assert.equal(versionLink('guide/index.md', items, '/26.3/'), '/26.3/')
  assert.equal(versionLink('1.21.11/classes/Client.md', items, '/26.3/',
    route => route === '/26.3/'), '/26.3/')
})

test('target links use the longest matching snapshot prefix', () => {
  const items = [
    { text: '26.3', link: '/26.3/' },
    { text: '26.30', link: '/26.30/' }
  ]
  assert.equal(versionLink('26.30/classes/Client.md', items, '/26.3/'),
    '/26.3/classes/Client')
  assert.equal(versionLink('26.3/classes/Client.md', items, '/26.30/'),
    '/26.30/classes/Client')
})

test('route existence reads the built VitePress hash map', () => {
  const previous = (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__
  try {
    (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__ = {
      '26.3_index.md': 'hash',
      '26.3_classes.md': 'hash',
      '26.3_classes_com_x_owner.inner.md': 'hash'
    }
    assert.equal(routeExists('/26.3/'), true)
    assert.equal(routeExists('/26.3'), true)
    assert.equal(routeExists('/26.3/classes'), true)
    assert.equal(routeExists('/26.3/classes/com/x/Owner.Inner'), true)
    assert.equal(routeExists('/26.3/classes/Missing'), false)
  } finally {
    if (previous === undefined) {
      delete (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__
    } else {
      (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__ = previous
    }
  }
})

test('route existence trusts the dev server when no hash map is built', () => {
  const previous = (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__
  try {
    delete (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__
    assert.equal(routeExists('/26.3/classes/Missing'), true)
  } finally {
    if (previous !== undefined) {
      (globalThis as { __VP_HASH_MAP__?: Record<string, string> }).__VP_HASH_MAP__ = previous
    }
  }
})
