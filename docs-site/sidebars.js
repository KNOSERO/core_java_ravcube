module.exports = {
  docs: [
    'index',
    {
      type: 'category',
      label: 'Pierwsze kroki',
      items: [
        'getting-started/index',
        'getting-started/project-map',
      ],
    },
    {
      type: 'category',
      label: 'Biblioteki',
      items: [
        'libraries/common',
        'libraries/cache',
        'libraries/pubsub',
        'libraries/idempotency',
        'libraries/data',
        'libraries/search',
        'libraries/event',
        'libraries/outbox',
        'libraries/logger',
        'libraries/stream',
        'libraries/security',
        'libraries/eureka',
        'libraries/fault-tolerance',
      ],
    },
    {
      type: 'category',
      label: 'Narzędzia do testów',
      items: [
        'test-modules/index',
        'test-modules/common',
        'test-modules/awaitility',
        'test-modules/redis',
        'test-modules/kafka',
        'test-modules/postgresql',
        'test-modules/elasticsearch',
        'test-modules/keycloak',
        'test-modules/eureka',
      ],
    },
  ],
};
