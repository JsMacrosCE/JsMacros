import type { DefaultTheme } from 'vitepress/theme'

/**
 * The guide is version-independent, so its sidebar is static.
 * API pages replace this with the snapshot navigation loaded for their
 * Minecraft target.
 */
export function createGuideSidebar(apiPrefix?: string): DefaultTheme.SidebarItem[] {
  const reference: DefaultTheme.SidebarItem[] = [
    { text: 'How to read the API reference', link: '/guide/reference/how-to-read' }
  ]
  if (apiPrefix) reference.push({ text: 'Open the API reference', link: `${apiPrefix}/` })

  reference.push({ text: "What's new", link: '/guide/changelog/' })

  return [
    {
      text: 'Getting started',
      items: [
        { text: 'Overview', link: '/guide/' },
        { text: 'Install and first script', link: '/guide/getting-started' },
        { text: 'Editor setup', link: '/guide/editor-setup' },
        { text: 'Languages and extensions', link: '/guide/languages' }
      ]
    },
    {
      text: 'Concepts',
      items: [
        { text: 'How a script runs', link: '/guide/concepts/how-scripts-run' },
        { text: 'Callbacks', link: '/guide/concepts/callbacks' },
        { text: 'Events', link: '/guide/concepts/events' },
        { text: 'Threading and the main thread', link: '/guide/concepts/threading' },
        { text: 'Sharing state', link: '/guide/concepts/shared-state' },
        { text: 'Profiles', link: '/guide/concepts/profiles' }
      ]
    },
    {
      text: 'Working with the game',
      collapsed: true,
      items: [
        { text: 'Player and world', link: '/guide/game/player-and-world' },
        { text: 'Item components', link: '/guide/game/item-components' },
        { text: 'Key binds and input', link: '/guide/game/keybinds' },
        { text: 'Custom commands', link: '/guide/game/custom-commands' },
        { text: 'HTTP and WebSockets', link: '/guide/game/requests' }
      ]
    },
    {
      text: 'On screen',
      collapsed: true,
      items: [
        { text: 'HUD and Draw2D', link: '/guide/ui/hud-and-draw2d' },
        { text: 'Custom screens', link: '/guide/ui/screens' }
      ]
    },
    {
      text: 'Advanced',
      collapsed: true,
      items: [
        { text: 'Finding blocks with WorldScanner', link: '/guide/advanced/world-scanner' },
        { text: 'Script type namespaces', link: '/guide/advanced/script-types' },
        { text: 'Raw Minecraft access and reflection', link: '/guide/advanced/raw-minecraft' },
        { text: 'Building extensions', link: '/guide/advanced/extensions' }
      ]
    },
    {
      text: 'Reference',
      items: reference
    }
  ]
}
