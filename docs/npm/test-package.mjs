// Check the packed files through TypeScript's normal node_modules resolution.
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdtempSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';

const project = mkdtempSync(join(tmpdir(), 'jsmacros-types-'));
try {
    execFileSync('npm', ['install', '--offline', '--no-audit', '--no-fund', '--ignore-scripts',
        '--prefix', project, resolve(process.argv[2])]);
    const root = join(project, 'node_modules/@jsmacrosce/types');
    const targets = readdirSync(root).filter(name => /^\d/.test(name));
    assert.ok(targets.length);
    const { version } = JSON.parse(readFileSync(join(root, 'package.json')));
    for (const target of targets) {
        const folder = join(root, target);
        const declarations = readdirSync(folder);
        assert.ok(declarations.includes(`JsMacros-${version}.d.ts`));
        assert.ok(declarations.every(name => name.endsWith('.d.ts') && !name.endsWith('.local.d.ts')));
        const runtimeIds = readFileSync(join(folder, 'McIdsAndEnums.d.ts'), 'utf8').includes('interface MinecraftRuntimeIds');
        writeFileSync(join(project, 'tsconfig.json'), JSON.stringify({
            compilerOptions: {
                target: 'ES2022',
                lib: ['ES2022'],
                types: [`@jsmacrosce/types/${target}`],
                allowJs: true,
                checkJs: true,
                skipLibCheck: true,
                noEmit: true
            }
        }));
        writeFileSync(join(project, 'hello.js'), 'Chat.log("Hello from JavaScript");');
        writeFileSync(join(project, 'main.ts'), `
            Chat.log("Hello");
            // @ts-expect-error The package must provide actual method types.
            Chat.noSuchMethod();
            const item: ItemId = "minecraft:stone";
            ${runtimeIds ? 'interface MinecraftRuntimeIds { ItemId: "pack:gear" }\nconst gear: MinecraftRuntimeId<"ItemId"> = "pack:gear";' : ''}
        `);
        execFileSync('tsc', ['-p', project], { stdio: 'inherit' });
        console.log(`Verified ${version} for Minecraft ${target}`);
    }
} finally {
    rmSync(project, { recursive: true, force: true });
}
