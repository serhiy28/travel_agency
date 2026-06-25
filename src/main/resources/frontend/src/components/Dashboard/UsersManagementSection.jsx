export function UsersManagementSection({
  users,
  loading,
  onChangeRole,
  onToggleStatus,
}) {
  if (loading || !users.length) {
    return null
  }

  return (
    <section className="section-block">
      <div className="section-title">
        <h2>Користувачі</h2>
        <span>{users.length}</span>
      </div>
      <div className="management-list">
        {users.map((user) => (
          <div className="management-row" key={user.id}>
            <div>
              <strong>{user.username}</strong>
              <span>{user.active ? 'Активний' : 'Заблокований'}</span>
            </div>
            <div className="row-actions">
              <select
                value={user.role || 'USER'}
                onChange={(event) => onChangeRole(user, event.target.value)}
              >
                <option value="USER">USER</option>
                <option value="MANAGER">MANAGER</option>
                <option value="ADMIN">ADMIN</option>
              </select>
              <button
                className="ghost-button"
                type="button"
                onClick={() => onToggleStatus(user)}
              >
                {user.active ? 'Заблокувати' : 'Розблокувати'}
              </button>
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}

