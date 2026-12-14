import fs from 'node:fs'
import path from 'node:path'

export type SidebarItem = { text: string; link: string }
export type SidebarNode = { name: string; link?: string; items: SidebarEntry[] }
export type SidebarEntry = SidebarItem | SidebarNode
export type SidebarData = {
  version: string
  minecraftVersion: string
  classes: SidebarNode[]
  events: SidebarNode[]
  libraries: SidebarNode[]
  /** Stable script names for Java types; optional so older snapshots still load. */
  types?: SidebarEntry[]
}
export type ApiSnapshot = {
  version: string
  minecraftVersion: string
  prefix: string
  sidebar: SidebarData
}

/**
 * Discover one generated snapshot per Minecraft target.
 *
 * The route is only the Minecraft version, so the same page addresses survive
 * a mod release. The mod version remains in the sidebar metadata for display.
 * Directories without a `sidebar-data.json`, such as `guide` and `public`, are
 * ordinary site content and are skipped.
 */
export function loadApiSnapshots(contentDir: string): ApiSnapshot[] {
  const snapshots: ApiSnapshot[] = []
  for (const minecraftVersion of directories(contentDir)) {
    const dir = path.join(contentDir, minecraftVersion)
    const dataPath = path.join(dir, 'sidebar-data.json')
    if (!fs.existsSync(dataPath)) continue
    const sidebar = JSON.parse(fs.readFileSync(dataPath, 'utf8')) as SidebarData
    if (typeof sidebar.version !== 'string' || !sidebar.version) {
      throw new Error(`API snapshot is missing its mod version: ${dataPath}`)
    }
    if (sidebar.minecraftVersion !== minecraftVersion) {
      throw new Error(`API snapshot metadata does not match its route: ${dir}`)
    }
    if (!fs.existsSync(path.join(dir, 'index.md'))) {
      throw new Error(`API snapshot is missing its overview: ${dir}`)
    }
    for (const group of ['libraries', 'classes', 'events'] as const) {
      if (!Array.isArray(sidebar[group])) throw new Error(`Invalid ${group} sidebar: ${dataPath}`)
    }
    if (sidebar.types !== undefined && !Array.isArray(sidebar.types)) {
      throw new Error(`Invalid types sidebar: ${dataPath}`)
    }
    snapshots.push({ version: sidebar.version, minecraftVersion, prefix: `/${minecraftVersion}`, sidebar })
  }
  return snapshots.sort((a, b) =>
    a.minecraftVersion.localeCompare(b.minecraftVersion, undefined, { numeric: true }))
}

function directories(dir: string): string[] {
  if (!fs.existsSync(dir)) return []
  return fs.readdirSync(dir, { withFileTypes: true }).filter(entry => entry.isDirectory()).map(entry => entry.name)
}
