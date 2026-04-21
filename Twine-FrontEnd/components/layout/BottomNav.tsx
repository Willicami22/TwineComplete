"use client"

import Link from "next/link"
import { usePathname } from "next/navigation"
import { useUser } from "@auth0/nextjs-auth0/client"
import { Home, User, LogIn } from "lucide-react"

export default function BottomNav() {
  const pathname = usePathname()
  const { user } = useUser()

  return (
    <nav
      aria-label="Mobile navigation"
      className="md:hidden fixed bottom-0 left-0 right-0 z-50 flex items-center justify-around border-t border-[#2f3336] bg-black/90 backdrop-blur-sm h-14"
    >
      <Link
        href={user ? "/home" : "/"}
        aria-label="Home"
        className={`flex flex-col items-center justify-center p-2 rounded-full transition-colors ${
          pathname === "/" || pathname === "/home"
            ? "text-foreground"
            : "text-[#71767b]"
        }`}
      >
        <Home
          size={24}
          strokeWidth={pathname === "/" || pathname === "/home" ? 2.5 : 1.8}
        />
      </Link>

      {user ? (
        <Link
          href="/profile"
          aria-label="Profile"
          className={`flex flex-col items-center justify-center p-2 rounded-full transition-colors ${
            pathname === "/profile" ? "text-foreground" : "text-[#71767b]"
          }`}
        >
          <User
            size={24}
            strokeWidth={pathname === "/profile" ? 2.5 : 1.8}
          />
        </Link>
      ) : (
        <a
          href="/auth/login"
          aria-label="Sign in"
          className="flex flex-col items-center justify-center p-2 text-[#1d9bf0]"
        >
          <LogIn size={24} strokeWidth={1.8} />
        </a>
      )}
    </nav>
  )
}
