import { defineConfig, presetAttributify, presetUno, transformerDirectives } from 'unocss';

export default defineConfig({
  rules: [[/^line-height-(.+)$/, ([, d]) => ({ 'line-height': `${+d / 4}rem` })]],
  shortcuts: [],
  presets: [presetUno(), presetAttributify()],
  transformers: [
    transformerDirectives(),
    // transformerVariantGroup(),
  ],
});
