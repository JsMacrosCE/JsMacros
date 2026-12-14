// Exercise the devkit as an editor project, including the example shipped to Python users.
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const os = require('node:os')
const { execFileSync } = require('node:child_process')
const ts = require('typescript')

assert(process.argv[2] && process.argv[3], 'Pass a Minecraft version and the matching npm tarball')
const target = path.resolve(__dirname, '../../../../build/docs/targets', process.argv[2])
const workspace = fs.mkdtempSync(path.join(os.tmpdir(), 'jsmacros-editor-'))

function suggestions(folder, config) {
  const script = path.join(folder, 'hello.js')
  const source = 'Chat.log("hello")\n/** @type {ItemId} */\nconst item = "";'
  fs.writeFileSync(script, source)
  const file = path.join(folder, 'jsconfig.json')
  fs.writeFileSync(file, JSON.stringify(config))
  const project = ts.getParsedCommandLineOfConfigFile(file, {}, {
    ...ts.sys,
    onUnRecoverableConfigFileDiagnostic: error => assert.fail(error.messageText)
  })
  assert.deepEqual(project.errors, [])
  assert(project.fileNames.includes(script))
  const service = ts.createLanguageService({
    ...ts.sys,
    useCaseSensitiveFileNames: () => ts.sys.useCaseSensitiveFileNames,
    getCompilationSettings: () => project.options,
    getScriptFileNames: () => project.fileNames,
    getScriptVersion: () => '1',
    getCurrentDirectory: () => folder,
    getScriptSnapshot: name => ts.sys.fileExists(name) ? ts.ScriptSnapshot.fromString(ts.sys.readFile(name)) : undefined,
    getDefaultLibFileName: ts.getDefaultLibFilePath
  })
  const names = position => service.getCompletionsAtPosition(script, position, {}).entries.map(e => e.name)
  assert(names(source.indexOf('log')).includes('log'))
  const ids = names(source.lastIndexOf('"'))
  assert(ids.includes('minecraft:stone'))
  service.dispose()
  return ids
}

try {
  fs.cpSync(path.join(target, 'typescript/headers'), path.join(workspace, 'headers'), { recursive: true })
  const config = require(path.join(target, 'typescript/jsconfig.json'))
  suggestions(workspace, config)
  // Both server projects resolve the same package from the parent directory.
  execFileSync('npm', ['install', '--offline', '--ignore-scripts', '--no-audit', '--no-fund',
    '--prefix', workspace, path.resolve(process.argv[3])])
  const servers = ['sky', 'survival']
  for (const name of servers) {
    const folder = path.join(workspace, name)
    fs.mkdirSync(folder)
    fs.writeFileSync(path.join(folder, 'McIdsAndEnums.local.d.ts'),
      `interface MinecraftRuntimeIds { ItemId: "${name}:gear" }`)
  }
  for (const name of servers) {
    const ids = suggestions(path.join(workspace, name), {
      compilerOptions: { ...config.compilerOptions, types: [`@jsmacrosce/types/${process.argv[2]}`] }
    })
    for (const server of servers) assert.equal(ids.includes(server + ':gear'), server === name)
  }

  fs.cpSync(path.join(target, 'python/JsMacrosAC'), path.join(workspace, 'JsMacrosAC'), { recursive: true })
  const readme = fs.readFileSync(path.join(target, 'python/README.md'), 'utf8')
  const example = readme.split('```python\n')[1].split('```')[0]
  // Pyright reports an unused ignore if Chat loses its type and accepts arbitrary members.
  fs.writeFileSync(path.join(workspace, 'hello.py'),
    example + '\nChat.noSuchMethod()  # pyright: ignore[reportAttributeAccessIssue]\n')
  fs.writeFileSync(path.join(workspace, 'pyrightconfig.json'),
    JSON.stringify({ reportUnnecessaryTypeIgnoreComment: 'error' }))
  execFileSync(process.execPath, [require.resolve('pyright/index.js'), 'hello.py'],
    { cwd: workspace, stdio: 'inherit' })
} finally {
  fs.rmSync(workspace, { recursive: true, force: true })
}
