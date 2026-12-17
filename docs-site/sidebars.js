const topic = (label, id, children = []) => children.length
  ? {
      type: 'category',
      label,
      link: {type: 'doc', id},
      items: children,
    }
  : id;

module.exports = {
  docs: [
    'index',
    {
      type: 'category',
      label: 'Pierwsze kroki',
      items: [
        'getting-started/index',
        'getting-started/configuration',
        'getting-started/versions',
        'getting-started/project-map',
      ],
    },
    {
      type: 'category',
      label: 'Biblioteki',
      items: [
        topic('Data', 'libraries/data', [
          'libraries/data/queries', 'libraries/data/views',
        ]),
        topic('Cache', 'libraries/cache', [
          'libraries/cache/redis', 'libraries/cache/operations',
        ]),
        topic('Event', 'libraries/event', [
          'libraries/event/communication', 'libraries/event/transactions', 'libraries/event/kafka',
          topic('Outbox', 'libraries/outbox', ['libraries/outbox/configuration']),
        ]),
        topic('Search', 'libraries/search', ['libraries/search/queries']),
        topic('Stream', 'libraries/stream', [
          'libraries/stream/refresh', 'libraries/stream/sse', 'libraries/stream/configuration', 'libraries/pubsub',
        ]),
        'libraries/logger',
        'libraries/idempotency',
        'libraries/security',
        'libraries/eureka',
        'libraries/fault-tolerance',
      ],
    },
    topic('Moduły testowe', 'test-modules/index', [
      'test-modules/redis',
      'test-modules/kafka',
      'test-modules/postgresql',
      'test-modules/elasticsearch',
      'test-modules/keycloak',
      'test-modules/eureka',
      'test-modules/awaitility',
      'test-modules/common',
    ]),
  ],
};
