const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');

const sourcePath = path.join(
  __dirname,
  '../../main/java/com/drivedeck/tubedeck/ui/screens/DistinctPlayerTransport.kt'
);
const source = fs.readFileSync(sourcePath, 'utf8');

assert.match(source, /val hapticsEnabled\s*=\s*LocalDeckVisuals\.current\.haptics/);
assert.match(source, /if\s*\(hapticsEnabled\)\s*\{/);
assert.match(source, /Build\.VERSION\.SDK_INT\s*>=\s*Build\.VERSION_CODES\.O_MR1/);
assert.match(source, /HapticFeedbackConstants\.KEYBOARD_TAP/);
assert.match(source, /else\s+HapticFeedbackConstants\.VIRTUAL_KEY/);
assert.match(source, /view\.performHapticFeedback\(feedback\)/);
assert.match(source, /onClick=\{tap\(action\)\}/);
assert.match(source, /onClick=\{tap\(if\(before\)backTen else forwardTen\)\}/);
assert.match(source, /onClick=\{tap\(toggle\)\}/);
assert.doesNotMatch(source, /HapticFeedbackType\.KeyboardTap/);

console.log('PASS player transport haptics: user preference gate, API 27+ keyboard tap, API 24–26 virtual-key fallback, and all transport actions');
