/**
 * Common messages for UI feedback
 */
export const messages = {
  voucher: {
    ordered: (title) => `Тур "${title}" додано до твоїх турів.`,
    deletedSuccessfully: (title) => `Тур "${title}" видалено.`,
    hotStatusChanged: (title) => `Гарячий статус для "${title}" оновлено.`,
    statusChanged: (title) => `Статус туру "${title}" змінено.`,
    created: 'Тур успішно створено.',
  },
  user: {
    statusChanged: (username) => `Статус користувача ${username} оновлено.`,
    roleChanged: (username) => `Роль користувача ${username} змінено.`,
  },
  server: {
    unavailable: 'Сервер недоступний. Перевір, чи Spring Boot запущений на 8080.',
    notFound: 'Ресурс не знайдений.',
    unauthorized: 'Відсутній доступ. Будь ласка, увійди.',
    forbidden: 'Доступ закритий.',
    error: 'Запит не виконано',
    loading: 'Завантаження...',
  },
}

