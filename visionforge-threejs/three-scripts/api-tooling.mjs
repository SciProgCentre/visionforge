// LLM generated code: inventories the Kotlin Three.js externals and compares them with pinned npm APIs.
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import ts from 'typescript';

const docsDirectory = path.dirname(fileURLToPath(import.meta.url));
const moduleDirectory = path.resolve(docsDirectory, '..');
const sourceDirectory = path.join(moduleDirectory, 'src', 'jsMain', 'kotlin', 'three');
const sourcePrefix = moduleDirectory;
const modifiers = '(?:(?:public|open|abstract|sealed|data|external|inline|value|enum|override|final|suspend|const|lateinit|operator|infix|tailrec|private|internal|protected|actual|expect)\\s+)';
const declarationPattern = new RegExp(`^\\s*(${modifiers}*)(class|interface|object|fun|val|var|typealias)\\s+(?:<[^>]+>\\s*)?(` + '`[^`]+`|[A-Za-z_$][\\w$]*' + ')');

function maskCommentsAndStrings(source) {
  return source.replace(/\/\*[\s\S]*?\*\/|\/\/[^\n]*|"(?:\\.|[^"\\])*"|'''[\s\S]*?'''/g, (fragment) =>
    fragment.replace(/[^\n]/g, ' '));
}

function declarationAt(line) {
  if (/^\s*(?:(?:public|private|internal|protected)\s+)?constructor\s*\(/.test(line)) {
    return { modifiers: line.trim().startsWith('private ') ? ['private'] : [], kind: 'constructor', name: 'constructor' };
  }
  const match = line.match(declarationPattern);
  if (!match) return null;
  const name = match[3].startsWith('`') ? match[3].slice(1, -1) : match[3];
  return { modifiers: match[1].trim().split(/\s+/).filter(Boolean), kind: match[2], name };
}

function jsNameBefore(lines, lineIndex) {
  for (let index = lineIndex - 1; index >= Math.max(0, lineIndex - 5); index -= 1) {
    const line = lines[index].trim();
    if (!line) continue;
    const match = line.match(/^@JsName\("([^"]+)"\)$/);
    if (match) return match[1];
    if (line.startsWith('@')) continue;
    break;
  }
  return null;
}

function signatureAt(lines, maskedLines, index) {
  const cleanLine = (line) => line.replace(/\/\/.*$/, '').trim();
  const result = [cleanLine(lines[index])];
  let balance = 0;
  let sawParenthesis = false;
  for (let lineIndex = index; lineIndex < lines.length; lineIndex += 1) {
    const masked = maskedLines[lineIndex];
    for (const character of masked) {
      if (character === '(') {
        balance += 1;
        sawParenthesis = true;
      } else if (character === ')') {
        balance -= 1;
      }
    }
    if (lineIndex !== index) result.push(cleanLine(lines[lineIndex]));
    if (!sawParenthesis || balance <= 0) break;
  }
  return result.join(' ').replace(/\s+/g, ' ').replace(/\s*\{\s*$/, '').trim();
}

function braceDepths(source) {
  const masked = maskCommentsAndStrings(source);
  const depths = [];
  let depth = 0;
  for (const line of masked.split('\n')) {
    depths.push(depth);
    for (const character of line) {
      if (character === '{') depth += 1;
      if (character === '}') depth -= 1;
    }
  }
  return { masked, depths };
}

function blockEnd(maskedSource, openIndex) {
  let depth = 0;
  for (let index = openIndex; index < maskedSource.length; index += 1) {
    if (maskedSource[index] === '{') depth += 1;
    if (maskedSource[index] === '}') {
      depth -= 1;
      if (depth === 0) return index;
    }
  }
  return maskedSource.length - 1;
}

function declarationBodyStart(masked, lines, depths, lineIndex) {
  const lineStart = lines.slice(0, lineIndex).join('\n').length + (lineIndex ? 1 : 0);
  const openIndex = masked.indexOf('{', lineStart);
  if (openIndex < 0) return -1;

  const nextDeclarationLine = masked.split('\n').findIndex((line, index) =>
    index > lineIndex && depths[index] === depths[lineIndex] && declarationAt(line));
  if (nextDeclarationLine < 0) return openIndex;
  const nextLineStart = lines.slice(0, nextDeclarationLine).join('\n').length + 1;
  return openIndex < nextLineStart ? openIndex : -1;
}

function directDeclarations(body) {
  const masked = maskCommentsAndStrings(body);
  const lines = body.split('\n');
  const maskedLines = masked.split('\n');
  const { depths } = braceDepths(body);
  const members = [];
  for (let index = 0; index < lines.length; index += 1) {
    if (depths[index] !== 0) continue;
    const declaration = declarationAt(maskedLines[index]);
    if (!declaration) continue;
    if (declaration.modifiers.includes('private')) continue;
    const openIndex = ['class', 'interface', 'object'].includes(declaration.kind)
      ? declarationBodyStart(masked, lines, depths, index)
      : -1;
    const nestedMembers = openIndex >= 0
      ? directDeclarations(body.slice(openIndex + 1, blockEnd(masked, openIndex)))
      : [];
    members.push({
      kind: declaration.kind,
      name: declaration.name,
      exportName: jsNameBefore(lines, index) ?? declaration.name,
      signature: signatureAt(lines, maskedLines, index),
      scope: 'instance',
      members: nestedMembers,
    });
  }

  const companion = /(?:^|\n)\s*companion\s+object\b[^\n]*\{/m.exec(masked);
  if (companion) {
    const openIndex = masked.indexOf('{', companion.index);
    const closeIndex = blockEnd(masked, openIndex);
    const companionBody = body.slice(openIndex + 1, closeIndex);
    members.push(...directDeclarations(companionBody).map((member) => ({ ...member, scope: 'static' })));
  }

  return members;
}

export function parseKotlinFile(source, relativePath) {
  source = source.replace(/\r\n/g, '\n');
  const module = source.match(/^\s*@file:JsModule\("([^"]+)"\)/m)?.[1];
  const packageName = source.match(/^\s*package\s+([^\s;]+)/m)?.[1] ?? '';
  if (!module) return [];

  const lines = source.split('\n');
  const { masked, depths } = braceDepths(source);
  const maskedLines = masked.split('\n');
  const declarations = [];

  for (let lineIndex = 0; lineIndex < lines.length; lineIndex += 1) {
    if (depths[lineIndex] !== 0) continue;
    const declaration = declarationAt(maskedLines[lineIndex]);
    if (!declaration || !declaration.modifiers.includes('external')) continue;

    const entry = {
      module,
      packageName,
      source: relativePath.replaceAll(path.sep, '/'),
      line: lineIndex + 1,
      kind: declaration.kind,
      name: declaration.name,
      exportName: jsNameBefore(lines, lineIndex) ?? declaration.name,
      signature: signatureAt(lines, maskedLines, lineIndex),
      members: [],
    };

    if (declaration.kind === 'class' || declaration.kind === 'interface' || declaration.kind === 'object') {
      const openIndex = declarationBodyStart(masked, lines, depths, lineIndex);
      if (openIndex >= 0) {
        const closeIndex = blockEnd(masked, openIndex);
        entry.members = directDeclarations(source.slice(openIndex + 1, closeIndex));
      }
    }

    declarations.push(entry);
  }
  return declarations;
}

function allKotlinFiles(directory) {
  return fs.readdirSync(directory, { withFileTypes: true }).flatMap((entry) => {
    const fullPath = path.join(directory, entry.name);
    return entry.isDirectory() ? allKotlinFiles(fullPath) : entry.name.endsWith('.kt') ? [fullPath] : [];
  }).sort();
}

export function collectDeclarations(sourceRoot = sourceDirectory) {
  return allKotlinFiles(sourceRoot).flatMap((file) => {
    const source = fs.readFileSync(file, 'utf8');
    const relativePath = path.relative(sourcePrefix, file);
    return parseKotlinFile(source, relativePath);
  }).sort((left, right) => left.module.localeCompare(right.module)
    || left.exportName.localeCompare(right.exportName)
    || left.source.localeCompare(right.source));
}

function isRuntimeDeclaration(declaration) {
  return declaration.kind !== 'interface' && declaration.kind !== 'typealias';
}

export function compareSurface(declarations, runtimeExports, typeExports) {
  const wrappedRuntime = new Set(declarations.filter(isRuntimeDeclaration).map((declaration) => declaration.exportName));
  const wrappedType = new Set(declarations.map((declaration) => declaration.exportName));
  const missingRuntime = declarations.filter((declaration) =>
    isRuntimeDeclaration(declaration) && !runtimeExports.has(declaration.exportName));
  const missingTypes = declarations.filter((declaration) =>
    !['interface', 'typealias'].includes(declaration.kind) && !typeExports.has(declaration.exportName));
  return {
    missingRuntime,
    missingTypes,
    unwrappedRuntime: [...runtimeExports].filter((name) => !wrappedRuntime.has(name)).sort(),
    unwrappedTypes: [...typeExports].filter((name) => !wrappedType.has(name)).sort(),
  };
}

function renderIndex(declarations, threeVersion) {
  const modules = new Map();
  for (const declaration of declarations) {
    if (!modules.has(declaration.module)) modules.set(declaration.module, []);
    modules.get(declaration.module).push(declaration);
  }
  const lines = [
    '<!-- Generated by `api-tooling.mjs index`; do not edit manually. -->',
    '# Three.js Kotlin wrapper API index',
    '',
    `Three.js npm version: \`${threeVersion}\`. Source: \`src/jsMain/kotlin/three\`.`,
    '',
    'This index lists declarations annotated as external and their declared members; inherited Kotlin and JavaScript members are not expanded here.',
    '',
    '## Modules',
    '',
  ];
  for (const [module, moduleDeclarations] of modules) {
    lines.push(`### \`${module}\``, '');
    for (const declaration of moduleDeclarations) {
      const sourceLink = `../${declaration.source}#L${declaration.line}`;
      const renderMember = (member) => {
        const nested = member.members.length ? ` { ${member.members.map(renderMember).join(', ')} }` : '';
        return `${member.scope === 'static' ? 'companion ' : ''}${member.signature}${nested}`;
      };
      const codeSpan = (signature) => signature.includes('`') ? `\`\` ${signature} \`\`` : `\`${signature}\``;
      const members = declaration.members.map(renderMember).map(codeSpan).join(', ');
      const suffix = members ? ` — ${members}` : '';
      lines.push(`- **\`${declaration.exportName}\`** (${codeSpan(declaration.signature)}; \`${declaration.packageName}\`) [source](${sourceLink})${suffix}`);
    }
    lines.push('');
  }
  return `${lines.join('\n')}\n`;
}

function readPackageVersion(name) {
  const packagePath = path.join(docsDirectory, 'node_modules', ...name.split('/'), 'package.json');
  return JSON.parse(fs.readFileSync(packagePath, 'utf8')).version;
}

function typeDeclarationPath(module, typesRoot) {
  if (module === 'three') return path.join(typesRoot, 'index.d.ts');
  if (module === 'three/webgpu') return path.join(typesRoot, 'src', 'Three.WebGPU.d.ts');
  if (!module.startsWith('three/')) return null;
  const relative = module.slice('three/'.length).replace(/\.js$/, '');
  const candidate = path.join(typesRoot, `${relative}.d.ts`);
  return fs.existsSync(candidate) ? candidate : null;
}

function moduleTypeExports(checker, sourceFile) {
  const moduleSymbol = checker.getSymbolAtLocation(sourceFile);
  if (!moduleSymbol) return new Map();
  return new Map(checker.getExportsOfModule(moduleSymbol).map((symbol) => [symbol.getName(), symbol]));
}

function resolveSymbol(checker, symbol) {
  return symbol.flags & ts.SymbolFlags.Alias ? checker.getAliasedSymbol(symbol) : symbol;
}

function propertiesOf(checker, symbol, isStatic = false) {
  const resolved = resolveSymbol(checker, symbol);
  try {
    const type = isStatic
      ? checker.getTypeOfSymbolAtLocation(resolved, resolved.valueDeclaration ?? resolved.declarations[0])
      : checker.getDeclaredTypeOfSymbol(resolved);
    return new Set(checker.getPropertiesOfType(type).map((property) => property.getName()).filter((name) => name !== 'constructor'));
  } catch {
    return new Set();
  }
}

function makeReport(declarations, modules, versions) {
  const lines = [
    '<!-- Generated by `api-tooling.mjs compare`; do not edit manually. -->',
    '# Three.js Kotlin wrapper comparison',
    '',
    `Compared with npm \`three@${versions.three}\` and \`@types/three@${versions.types}\` using the matching package modules.`,
    '',
    '## Summary',
    '',
    '| Module | Runtime status | Runtime exports | Wrapped runtime names | Runtime coverage | Type status | Type exports | Wrapped type names | Missing runtime names | Missing type names |',
    '| --- | --- | ---: | ---: | ---: | --- | ---: | ---: | ---: | ---: |',
  ];

  const mismatches = [];
  const uncoveredRuntime = [];
  const uncoveredMembers = [];
  let runtimeCount = 0;
  let coveredRuntimeCount = 0;
  let typeCount = 0;
  let coveredTypeCount = 0;

  for (const [module, api] of modules) {
    const moduleDeclarations = declarations.filter((declaration) => declaration.module === module);
    const comparison = compareSurface(moduleDeclarations, api.runtimeExports, api.typeExports);
    const missingRuntime = api.runtimeError ? [] : comparison.missingRuntime;
    const missingTypes = api.typeError ? [] : comparison.missingTypes;
    const wrappedRuntime = new Set(moduleDeclarations.filter(isRuntimeDeclaration).map((declaration) => declaration.exportName));
    const wrappedType = new Set(moduleDeclarations.map((declaration) => declaration.exportName));
    const runtimeCovered = [...api.runtimeExports].filter((name) => wrappedRuntime.has(name)).length;
    const typeCovered = [...api.typeExports.keys()].filter((name) => wrappedType.has(name)).length;
    if (!api.runtimeError) {
      runtimeCount += api.runtimeExports.size;
      coveredRuntimeCount += runtimeCovered;
    }
    if (!api.typeError) {
      typeCount += api.typeExports.size;
      coveredTypeCount += typeCovered;
    }

    const coverage = api.runtimeError ? '—' : `${runtimeCovered}/${api.runtimeExports.size} (${api.runtimeExports.size ? (100 * runtimeCovered / api.runtimeExports.size).toFixed(1) : '0.0'}%)`;
    lines.push(`| \`${module}\` | ${api.runtimeError ? 'unavailable' : 'available'} | ${api.runtimeError ? '—' : api.runtimeExports.size} | ${wrappedRuntime.size} | ${coverage} | ${api.typeError ? 'unavailable' : 'available'} | ${api.typeError ? '—' : api.typeExports.size} | ${wrappedType.size} | ${api.runtimeError ? '—' : missingRuntime.length} | ${api.typeError ? '—' : missingTypes.length} |`);

    for (const declaration of missingRuntime) {
      mismatches.push(`- \`${module}\`: runtime export \`${declaration.exportName}\` (Kotlin ${declaration.kind}, [source](${`../${declaration.source}#L${declaration.line}`})) is not present.`);
    }
    for (const declaration of missingTypes) {
      mismatches.push(`- \`${module}\`: declaration \`${declaration.exportName}\` (Kotlin ${declaration.kind}, [source](${`../${declaration.source}#L${declaration.line}`})) is absent from the matching type module.`);
    }
    if (!api.runtimeError && comparison.unwrappedRuntime.length) uncoveredRuntime.push({ module, names: comparison.unwrappedRuntime });

    for (const declaration of moduleDeclarations) {
      const typeSymbol = api.typeExports.get(declaration.exportName);
      if (!typeSymbol || !['class', 'interface', 'object'].includes(declaration.kind)) continue;
      const instanceProperties = propertiesOf(api.checker, typeSymbol, declaration.kind === 'object');
      const staticProperties = declaration.kind === 'class' ? propertiesOf(api.checker, typeSymbol, true) : new Set();
      const wrappedInstance = declaration.members.filter((member) => member.scope === 'instance' && ['val', 'var', 'fun'].includes(member.kind));
      const wrappedStatic = declaration.members.filter((member) => member.scope === 'static' && ['val', 'var', 'fun'].includes(member.kind));
      for (const member of wrappedInstance) {
        if (!instanceProperties.has(member.exportName)) {
          mismatches.push(`- \`${module}\` \`${declaration.exportName}.${member.exportName}\`: Kotlin member name is not present in the matching TypeScript type.`);
        }
      }
      for (const member of wrappedStatic) {
        if (!staticProperties.has(member.exportName)) {
          mismatches.push(`- \`${module}\` \`${declaration.exportName}.${member.exportName}\`: Kotlin companion member name is not present in the TypeScript static type.`);
        }
      }
      const instanceCoverage = new Set(wrappedInstance.filter((member) => instanceProperties.has(member.exportName)).map((member) => member.exportName)).size;
      const staticCoverage = new Set(wrappedStatic.filter((member) => staticProperties.has(member.exportName)).map((member) => member.exportName)).size;
      const allUpstream = instanceProperties.size + staticProperties.size;
      const wrappedUpstream = instanceCoverage + staticCoverage;
      if (allUpstream > wrappedUpstream) {
        uncoveredMembers.push({
          module,
          name: declaration.exportName,
          missing: allUpstream - wrappedUpstream,
          total: allUpstream,
        });
      }
    }
  }

  lines.push('', `Overall runtime coverage: ${coveredRuntimeCount}/${runtimeCount} (${runtimeCount ? (100 * coveredRuntimeCount / runtimeCount).toFixed(1) : '0.0'}%).`, `Overall type-export coverage: ${coveredTypeCount}/${typeCount} (${typeCount ? (100 * coveredTypeCount / typeCount).toFixed(1) : '0.0'}%).`, '');
  const unavailableModules = [...modules].filter(([, api]) => api.runtimeError || api.typeError);
  lines.push('## Unavailable module APIs', '');
  if (unavailableModules.length) {
    for (const [module, api] of unavailableModules) {
      const details = [api.runtimeError && `runtime: ${api.runtimeError}`, api.typeError && `types: ${api.typeError}`].filter(Boolean).join('; ');
      lines.push(`- \`${module}\`: ${details}.`);
    }
  } else {
    lines.push('All declared Three.js modules resolved in both packages.');
  }
  const moduleNotes = [...modules].filter(([, api]) => api.runtimeNote);
  if (moduleNotes.length) {
    lines.push('', '## Module path normalization', '');
    for (const [module, api] of moduleNotes) lines.push(`- \`${module}\`: ${api.runtimeNote}.`);
  }
  lines.push('', '## Wrapper declarations not found upstream', '');
  if (mismatches.length) lines.push(...mismatches);
  else lines.push('No missing exports or wrapper member names were found.');
  lines.push('', '## Runtime exports without a Kotlin wrapper', '');
  if (uncoveredRuntime.length) {
    for (const entry of uncoveredRuntime) lines.push(`- \`${entry.module}\` (${entry.names.length}): ${entry.names.map((name) => `\`${name}\``).join(', ')}`);
  } else {
    lines.push('All runtime exports in the compared modules have a Kotlin declaration.');
  }
  lines.push('', '## Member coverage', '', 'Member checks compare names only. For each wrapper type, the report counts upstream TypeScript properties/methods not represented by direct Kotlin members; inherited behavior, overloads, parameter/return types, nullability, and defaults are not validated.', '');
  if (uncoveredMembers.length) {
    for (const entry of uncoveredMembers.sort((left, right) => right.missing - left.missing || left.name.localeCompare(right.name))) {
      lines.push(`- \`${entry.module}\` \`${entry.name}\`: ${entry.missing}/${entry.total} upstream member names are not declared directly in the Kotlin wrapper.`);
    }
  } else {
    lines.push('No upstream member-name gaps were found for the compared wrapper types.');
  }
  lines.push('', '## Interpretation', '', '- Kotlin external interfaces and type aliases are structural, type-only declarations; they are not checked as named package exports.', '- Coverage totals omit modules whose runtime or type declarations could not be resolved; those paths are listed under unavailable module APIs.', '- Export and member name matches are not proof of signature or behavior compatibility.', '');
  return `${lines.join('\n')}\n`;
}

async function loadApis(declarations) {
  const modules = [...new Set(declarations.map((declaration) => declaration.module))].sort();
  const typesRoot = path.join(docsDirectory, 'node_modules', '@types', 'three');
  if (!fs.existsSync(path.join(typesRoot, 'index.d.ts'))) throw new Error(`Missing @types/three package under ${typesRoot}`);
  const typePaths = new Map(modules.map((module) => [module, typeDeclarationPath(module, typesRoot)]));

  const program = ts.createProgram({
    rootNames: [...new Set([...typePaths.values()].filter(Boolean))],
    options: {
      module: ts.ModuleKind.NodeNext,
      moduleResolution: ts.ModuleResolutionKind.NodeNext,
      target: ts.ScriptTarget.ESNext,
      skipLibCheck: true,
      types: [],
    },
  });
  const checker = program.getTypeChecker();
  const apis = new Map();
  for (const module of modules) {
    const typePath = typePaths.get(module);
    const sourceFile = typePath ? program.getSourceFile(typePath) : null;
    let runtimeExports = new Set();
    let runtimeError = null;
    let runtimeNote = null;
    try {
      const runtime = await import(module);
      runtimeExports = new Set(Object.keys(runtime));
    } catch (error) {
      if (module.startsWith('three/') && !module.endsWith('.js')) {
        try {
          const runtime = await import(`${module}.js`);
          runtimeExports = new Set(Object.keys(runtime));
          runtimeNote = `The wrapper specifier omits ".js"; compared the package file \`${module}.js\``;
        } catch (fallbackError) {
          runtimeError = fallbackError.code ? `module could not be resolved (${fallbackError.code})` : `runtime import failed (${fallbackError.name})`;
        }
      } else {
        runtimeError = error.code ? `module could not be resolved (${error.code})` : `runtime import failed (${error.name})`;
      }
    }
    apis.set(module, {
      runtimeExports,
      runtimeError,
      runtimeNote,
      typeError: !typePath ? 'no matching declaration file in @types/three' : !sourceFile ? 'TypeScript did not load the matching declaration file' : null,
      typeExports: sourceFile ? moduleTypeExports(checker, sourceFile) : new Map(),
      checker,
    });
  }
  return apis;
}

async function main(command) {
  const declarations = collectDeclarations();
  const threeVersion = readPackageVersion('three');
  if (command === 'index') {
    fs.writeFileSync(path.join(docsDirectory, 'three-api-index.md'), renderIndex(declarations, threeVersion), 'utf8');
    console.log(`Wrote three-api-index.md (${declarations.length} external declarations, three@${threeVersion}).`);
    return;
  }
  if (command !== 'compare') throw new Error('Usage: node api-tooling.mjs <index|compare>');

  const threeDeclarations = declarations.filter((declaration) => declaration.module === 'three' || declaration.module.startsWith('three/'));
  const modules = await loadApis(threeDeclarations);
  const report = makeReport(threeDeclarations, modules, {
    three: threeVersion,
    types: readPackageVersion('@types/three'),
  });
  fs.writeFileSync(path.join(docsDirectory, 'three-api-comparison.md'), report, 'utf8');
  console.log(`Wrote three-api-comparison.md (${modules.size} Three.js modules, ${threeDeclarations.length} external declarations).`);
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main(process.argv[2]).catch((error) => {
    console.error(error.stack ?? error);
    process.exitCode = 1;
  });
}