const path = require('path');

module.exports = {
  title: 'JCube',
  tagline: 'Biblioteki integracyjne dla aplikacji Spring.',
  i18n: {
    defaultLocale: 'pl',
    locales: ['pl'],
  },
  url: process.env.DOCS_URL || 'http://localhost:3000',
  baseUrl: process.env.DOCS_BASE_URL || '/',
  markdown: {
    mermaid: true,
  },
  themes: ['@docusaurus/theme-mermaid'],
  clientModules: [require.resolve('d3-transition')],
  organizationName: 'KNOSERO',
  projectName: 'jcube',
  onBrokenLinks: 'warn',
  onBrokenMarkdownLinks: 'warn',
  presets: [
    [
      'classic',
      {
        docs: {
          path: path.resolve(__dirname, '..', 'docs'),
          routeBasePath: '/',
          sidebarPath: require.resolve('./sidebars.js'),
        },
        blog: false,
        theme: {
          customCss: require.resolve('./src/css/custom.css'),
        },
      },
    ],
  ],
  themeConfig: {
    navbar: {
      title: 'JCube',
      items: [
        {to: '/', label: 'Start', position: 'left'},
        {to: '/getting-started/project-map', label: 'Biblioteki', position: 'left'},
        {to: '/test-modules', label: 'Testy', position: 'left'},
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {
          title: 'Biblioteki',
          items: [
            {label: 'Biblioteki produkcyjne', to: '/libraries/cache'},
            {label: 'Narzędzia do testów', to: '/test-modules'},
          ],
        },
      ],
    },
    prism: {
      additionalLanguages: ['java', 'kotlin', 'powershell'],
    },
  },
};
