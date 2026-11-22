import type { Config } from 'tailwindcss';

export default {
  content: ['./index.html', './src/**/*.{vue,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#141414',
        mist: '#ece9e1',
        paper: '#f8f8f4',
      },
      fontFamily: {
        sans: ['Manrope', 'Noto Sans SC', 'sans-serif'],
      },
      boxShadow: {
        float: '0 24px 80px rgba(0, 0, 0, 0.08)',
        soft: '0 14px 40px rgba(0, 0, 0, 0.08)',
      },
      keyframes: {
        fadeRise: {
          '0%': { opacity: '0', transform: 'translateY(18px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        drift: {
          '0%, 100%': { transform: 'translate3d(0, 0, 0)' },
          '50%': { transform: 'translate3d(0, 10px, 0)' },
        },
      },
      animation: {
        'fade-rise': 'fadeRise 0.8s ease forwards',
        drift: 'drift 8s ease-in-out infinite',
      },
    },
  },
  plugins: [],
} satisfies Config;
