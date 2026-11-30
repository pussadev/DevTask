
const TOKEN_KEY = 'devtask:token'
const EXPIRATION_KEY = 'devtask:expiration'

export const session = {
  save(token: string, expiresIn: number): void {
    const expiration = Date.now() + expiresIn * 1000

    sessionStorage.setItem(TOKEN_KEY, token)
    sessionStorage.setItem(
      EXPIRATION_KEY,
      String(expiration),
    )
  },

  getToken(): string | null {
    const token = sessionStorage.getItem(TOKEN_KEY)

    const expiration = Number(
      sessionStorage.getItem(EXPIRATION_KEY),
    )

    if (
      !token ||
      !Number.isFinite(expiration) ||
      expiration <= Date.now()
    ) {
      this.clear()
      return null
    }

    return token
  },

  clear(): void {
    sessionStorage.removeItem(TOKEN_KEY)
    sessionStorage.removeItem(EXPIRATION_KEY)
  },

  isAuthenticated(): boolean {
    return this.getToken() !== null
  },
}
