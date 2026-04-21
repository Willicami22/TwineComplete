"use client"

import { useEffect, useRef } from "react"
import { useUser } from "@auth0/nextjs-auth0/client"

export default function UserSync() {
  const { user, isLoading } = useUser()
  const synced = useRef(false)

  useEffect(() => {
    if (isLoading || !user || synced.current) return
    synced.current = true

    fetch("/api/users/sync", { method: "POST" }).catch(() => {})
  }, [user, isLoading])

  return null
}
