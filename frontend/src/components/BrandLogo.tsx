import React from 'react';

interface BrandLogoProps {
  compact?: boolean;
}

export const BrandLogo: React.FC<BrandLogoProps> = ({ compact = false }) => (
  <div className="flex items-center gap-2.5 select-none">
    <svg
      width="30"
      height="30"
      viewBox="0 0 36 36"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className="shrink-0 drop-shadow-[0_0_12px_rgba(124,58,237,0.65)]"
      aria-hidden="true"
    >
      <defs>
        <linearGradient id="intellispend-mark" x1="2" y1="30" x2="34" y2="6" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#8B5CF6" />
          <stop offset="55%" stopColor="#6366F1" />
          <stop offset="100%" stopColor="#38BDF8" />
        </linearGradient>
      </defs>
      <path
        d="M5 25.5V15.5C5 13.5 7.5 12.6 8.9 14.1L14.3 20.2C15.5 21.6 17.7 21.4 18.7 19.8L25.5 9.2C26.9 7.1 30.2 8.1 30.2 10.6V25.5"
        stroke="url(#intellispend-mark)"
        strokeWidth="4.6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <circle cx="30.2" cy="8.5" r="2.6" fill="#38BDF8" />
    </svg>
    {!compact && (
      <span className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">
        IntelliSpend <span className="text-indigo-400 font-semibold">AI</span>
      </span>
    )}
  </div>
);
