# Структура фронтенд-проекту

Фронтенд-код розділений на модулі для кращої організації та підтримки.

## Структура папок

```
src/
├── components/          # Переиспользуемые компоненты
│   ├── Header.jsx      # Заголовок сайту
│   ├── ProtectedRoute.jsx # Захищений маршрут
│   ├── VoucherGrid.jsx # Сітка туристичних путівок
│   ├── AuthCard.jsx    # Картка аутентифікації
│   ├── TextField.jsx   # Текстове поле
│   ├── SelectField.jsx # Поле вибору
│   ├── Feedback.jsx    # Повідомлення про помилку/успіх
│   ├── PageState.jsx   # Стан сторінки (завантаження, помилка)
│   └── index.js        # Експорти компонентів
│
├── contexts/           # React контексти
│   └── AuthContext.jsx # Контекст аутентифікації та користувача
│
├── pages/              # Сторінки додатку
│   ├── CatalogPage.jsx # Сторінка каталогу путівок
│   ├── LoginPage.jsx   # Сторінка входу
│   ├── RegisterPage.jsx # Сторінка реєстрації
│   ├── DashboardPage.jsx # Сторінка кабінету
│   ├── VoucherFormPage.jsx # Сторінка форми для створення/редагування туру
│   └── index.js        # Експорти сторінок
│
├── utils/              # Утилітні функції
│   ├── formatters.js   # Функції форматування (дата, гроші, enum)
│   └── constants.js    # Константи (emptyVoucherForm)
│
├── api/                # API клієнт
│   └── client.js       # Конфігурація HTTP клієнта
│
├── App.jsx             # Головний компонент додатку
├── main.jsx            # Точка входу
└── index.css           # Глобальні стилі
```

## Компоненти

### Components (components/)

- **Header** - Заголовок сайту з навігацією
- **ProtectedRoute** - HOC для захисту маршрутів (вимагає аутентифікації)
- **VoucherGrid** - Мережа карток туристичних путівок
- **AuthCard** - Контейнер для форм входу/реєстрації
- **TextField** - Переиспользуемое текстове поле
- **SelectField** - Переиспользуемое поле вибору
- **Feedback** - Компонент повідомлень про помилку/успіх
- **PageState** - Компонент для відображення стану сторінки

### Pages (pages/)

- **CatalogPage** - Huvudная сторінка з каталогом туристичних путівок та фільтрами
- **LoginPage** - Форма входу
- **RegisterPage** - Форма реєстрації
- **DashboardPage** - Кабінет користувача з керуванням турами та користувачами
- **VoucherFormPage** - Форма для створення/редагування туру (тільки для адміністраторів)

### Contexts (contexts/)

- **AuthContext** - Контекст для управління станом аутентифікації, користувачем та операціями входу/виходу

### Utils (utils/)

- **formatters.js** - Функції для форматування:
  - `formatEnum()` - Форматует enum значення
  - `formatMoney()` - Форматує грошові суми
  - `formatDate()` - Форматує дати
  
- **constants.js** - Константи:
  - `emptyVoucherForm` - Порожний об'єкт форми путівки

## Як використовувати компоненти

### Імпорт сторінок
```jsx
import { CatalogPage, LoginPage, DashboardPage } from './pages'
```

### Імпорт компонентів
```jsx
import { Header, ProtectedRoute, VoucherGrid } from './components'
```

### Використання контексту аутентифікації
```jsx
import { useAuth } from './contexts/AuthContext'

function MyComponent() {
  const { isAuthenticated, currentUser, logout } = useAuth()
  // ...
}
```

### Імпорт утилітних функцій
```jsx
import { formatEnum, formatMoney, formatDate } from './utils/formatters'
import { emptyVoucherForm } from './utils/constants'
```

## Роутинг

Основні маршрути визначені в `App.jsx`:

- `/` - Каталог путівок (доступно всім)
- `/login` - Форма входу
- `/register` - Форма реєстрації
- `/dashboard` - Кабінет користувача (захищений маршрут)
- `/admin/vouchers/new` - Форма для створення туру (тільки для адміністраторів)
- `/admin/vouchers/:voucherId/edit` - Форма для редагування туру (тільки для адміністраторів)

