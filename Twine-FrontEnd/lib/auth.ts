import { auth0 } from "./auth0"

export { auth0 }
export const getSession = () => auth0.getSession()
export const getAccessToken = () => auth0.getAccessToken()
