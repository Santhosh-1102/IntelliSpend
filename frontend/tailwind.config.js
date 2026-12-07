/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', 'Plus Jakarta Sans', 'system-ui', 'sans-serif'],
      },
      colors: {
        obsidian: {
          950: '#060812',
          900: '#0B0F1D',
          850: '#101528',
          800: '#161C34',
        },
      },
      boxShadow: {
        glow: '0 0 40px -8px rgba(124, 58, 237, 0.45)',
        glass: '0 24px 60px -15px rgba(2, 6, 23, 0.75)',
      },
    },
  },
  plugins: [],
};
