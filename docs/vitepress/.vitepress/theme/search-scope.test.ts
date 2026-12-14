import assert from 'node:assert/strict'
import test from 'node:test'
import { createSearchScopeFilter, scopePrefix } from './search-scope.ts'

const prefixes = ['/1.21.8', '/26.1.2', '/26.1']

type Filter = (result: { id: string }) => boolean

/** The filter reads the current path when it runs, so the stub has to stay. */
function atPath(
  pathname: string,
  run: (filter: Filter) => void,
  guidePrefix = '',
  fallbackPrefix = ''
) {
  const previous = (globalThis as any).window
  ;(globalThis as any).window = { location: { pathname } }
  try {
    run(createSearchScopeFilter(prefixes, guidePrefix, fallbackPrefix))
  } finally {
    ;(globalThis as any).window = previous
  }
}

test('a page belongs to the snapshot its path starts with', () => {
  assert.equal(scopePrefix('/26.1.2/classes/Client.md', prefixes), '/26.1.2/')
  assert.equal(scopePrefix('/26.1/classes/Client.md', prefixes), '/26.1/')
  assert.equal(scopePrefix('/index.md', prefixes), '')
})

test('a longer Minecraft version is not mistaken for a shorter one', () => {
  assert.equal(scopePrefix('/26.1.2/classes/Client.md', prefixes), '/26.1.2/')
  assert.equal(scopePrefix('/26.1/classes/Client.md', prefixes), '/26.1/')
})

test('the filter keeps only the results of the current snapshot', () => {
  atPath('/26.1.2/classes/Client.md', filter => {
    assert.equal(filter({ id: '/26.1.2/classes/Client#methods' }), true)
    assert.equal(filter({ id: '/26.1.2/libraries/Hud' }), true)
    assert.equal(filter({ id: '/1.21.8/classes/Client' }), false)
    assert.equal(filter({ id: '/26.1/classes/Client' }), false)
  })
})

test('a page outside every snapshot searches the whole site', () => {
  atPath('/index.md', filter => {
    assert.equal(filter({ id: '/26.1.2/classes/Client' }), true)
    assert.equal(filter({ id: '/1.21.8/classes/Client' }), true)
  })
})

test('a deployed base stays part of the compared prefix', () => {
  atPath('/docs/26.1.2/classes/Client.md', filter => {
    assert.equal(filter({ id: '/docs/26.1.2/classes/Client' }), true)
    assert.equal(filter({ id: '/docs/1.21.8/classes/Client' }), false)
  })
})

test('the filter agrees with the prefix helper', () => {
  for (const pathname of [
    '/26.1.2/classes/Client.md',
    '/1.21.8/libraries/Hud',
    '/26.1/events/Tick',
    '/index.md'
  ]) {
    const prefix = scopePrefix(pathname, prefixes)
    atPath(pathname, filter => {
      for (const id of [
        '/26.1.2/classes/Client',
        '/1.21.8/classes/Client',
        '/26.1/classes/Client'
      ]) {
        assert.equal(filter({ id }), prefix === '' || id.startsWith(prefix))
      }
    })
  }
})

test('the filter survives the site data round trip', () => {
  atPath('/26.1.2/classes/Client.md', filter => {
    const restored = new Function(`return ${filter.toString()}`)() as Filter
    assert.equal(restored({ id: '/26.1.2/classes/Client' }), true)
    assert.equal(restored({ id: '/1.21.8/classes/Client' }), false)
  })
})

test('a guide page searches only the guide', () => {
  atPath('/guide/concepts/events.md', filter => {
    assert.equal(filter({ id: '/guide/concepts/events#cancellable-events' }), true)
    assert.equal(filter({ id: '/guide/getting-started' }), true)
    assert.equal(filter({ id: '/26.1.2/classes/Client' }), false)
  }, '/guide/', '/26.1.2')
})

test('the home page searches the guide and the latest reference', () => {
  atPath('/index.md', filter => {
    assert.equal(filter({ id: '/guide/concepts/events' }), true)
    assert.equal(filter({ id: '/26.1.2/classes/Client' }), true)
    assert.equal(filter({ id: '/1.21.8/classes/Client' }), false)
  }, '/guide/', '/26.1.2')
})

test('a deployed base stays part of the guide scope', () => {
  atPath('/docs/guide/concepts/events.md', filter => {
    assert.equal(filter({ id: '/docs/guide/concepts/events#cancellable-events' }), true)
    assert.equal(filter({ id: '/docs/guide/getting-started' }), true)
    assert.equal(filter({ id: '/docs/26.1.2/classes/Client' }), false)
  }, '/guide/', '/26.1.2')
})
