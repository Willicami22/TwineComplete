"use client"

import Link from "next/link"
import { usePathname } from "next/navigation"
import { useUser } from "@auth0/nextjs-auth0/client"
import { Home, User, LogIn, LogOut } from "lucide-react"

function TwineLogo() {
  return (
    <svg
      viewBox="0 0 40 40"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className="w-8 h-8"
      aria-label="Twine logo"
    >
      {/* Stylised interlocked loops — representing "twine" / connection */}
      <circle cx="14" cy="20" r="9" stroke="#1d9bf0" strokeWidth="3" fill="none" />
      <circle cx="26" cy="20" r="9" stroke="#ffffff" strokeWidth="3" fill="none" />
    </svg>
  )
}

function NavItem({
  href,
  label,
  icon: Icon,
  active,
}: {
  href: string
  label: string
  icon: React.ElementType
  active: boolean
}) {
  return (
    <Link
      href={href}
      className={`flex items-center gap-4 px-3 py-3 rounded-full transition-colors w-fit max-w-full hover:bg-[#1a1a1a] ${
        active ? "font-bold text-foreground" : "text-foreground font-normal"
      }`}
    >
      <Icon
        size={24}
        className={active ? "text-foreground" : "text-foreground"}
        strokeWidth={active ? 2.5 : 1.8}
      />
      <span className="hidden xl:block text-xl">{label}</span>
    </Link>
  )
}

export default function Sidebar() {
  const pathname = usePathname()
  const { user, isLoading } = useUser()

  const initials = user
    ? ((user.nickname as string) ?? (user.name as string) ?? "U")
        .split(/[\s_@]/)
        .slice(0, 2)
        .map((w: string) => w[0]?.toUpperCase() ?? "")
        .join("")
    : ""

  return (
    <aside className="hidden md:flex flex-col h-screen sticky top-0 w-16 xl:w-64 px-2 xl:px-3 py-2 border-r border-[#2f3336] flex-shrink-0">
      {/* Logo */}
      <Link
        href="/"
        className="flex items-center justify-center xl:justify-start p-3 rounded-full hover:bg-[#1a1a1a] transition-colors w-fit"
        aria-label="Twine home"
      >
        <TwineLogo />
        <span className="hidden xl:block ml-2 text-xl font-bold text-foreground">
          Twine
        </span>
      </Link>

      {/* Nav links */}
      <nav className="flex flex-col mt-2 gap-1" aria-label="Main navigation">
        <NavItem
          href={user ? "/home" : "/"}
          label="Home"
          icon={Home}
          active={pathname === "/" || pathname === "/home"}
        />
        {user && (
          <NavItem
            href="/profile"
            label="Profile"
            icon={User}
            active={pathname === "/profile"}
          />
        )}
      </nav>

      <div className="flex-1" />

      {/* Login / Logout */}
      {!isLoading && (
        <div className="mb-4">
          {user ? (
            <div className="flex flex-col gap-2">
              {/* User info */}
              <div className="flex items-center gap-3 px-3 py-2 rounded-2xl hover:bg-[#1a1a1a] transition-colors cursor-default">
                {user.picture ? (
                  <img
                    src={user.picture as string}
                    alt={(user.name as string) ?? "Avatar"}
                    className="w-9 h-9 rounded-full flex-shrink-0 object-cover"
                  />
                ) : (
                  <div className="w-9 h-9 rounded-full bg-[#1d9bf0] flex items-center justify-center text-white text-sm font-bold flex-shrink-0 select-none">
                    {initials}
                  </div>
                )}
                <div className="hidden xl:block min-w-0">
                  <p className="text-sm font-bold text-foreground truncate">
                    {(user.name as string) ?? (user.nickname as string)}
                  </p>
                  <p className="text-xs text-[#71767b] truncate">
                    {user.email as string}
                  </p>
                </div>
              </div>
              {/* Logout */}
              <a
                href="/auth/logout"
                className="flex items-center gap-4 px-3 py-3 rounded-full hover:bg-[#1a1a1a] transition-colors text-foreground w-fit"
              >
                <LogOut size={22} strokeWidth={1.8} />
                <span className="hidden xl:block text-sm font-medium">
                  Sign out
                </span>
              </a>
            </div>
          ) : (
            <a
              href="/auth/login"
              className="flex items-center gap-4 px-3 py-3 rounded-full hover:bg-[#1d9bf0]/10 transition-colors text-[#1d9bf0] w-fit"
            >
              <LogIn size={22} strokeWidth={1.8} />
              <span className="hidden xl:block text-sm font-medium">
                Sign in
              </span>
            </a>
          )}
        </div>
      )}
    </aside>
  )
}
