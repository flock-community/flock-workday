module.exports = {
  testEnvironment: 'jsdom',
  preset: 'ts-jest',
  testMatch: [
    '**/src/**/*.spec.ts',
    '**/src/**/*.spec.tsx',
    '**/src/**/*.test.ts',
    '**/src/**/*.test.tsx',
  ],
  testPathIgnorePatterns: [
    '/node_modules/',
    '/tests/', // Ignore Playwright tests
    '/dist/',
    '/.claude/', // Ignore Claude worktree copies of the repo
  ],
  transform: {
    '^.+\\.(ts|tsx)$': 'ts-jest',
  },
  moduleFileExtensions: ['ts', 'tsx', 'js', 'jsx', 'json'],
  // setupFilesAfterEnv: ['<rootDir>/src/setupTests.ts'],
  moduleNameMapper: {
    '^@workday-core$': '<rootDir>/workday-application/src/main/react/core',
    '^@workday-core/(.*)$':
      '<rootDir>/workday-application/src/main/react/core/$1',
    '^@workday-user$': '<rootDir>/workday-application/src/main/react/user',
    '^@workday-user/(.*)$':
      '<rootDir>/workday-application/src/main/react/user/$1',
  },
};
