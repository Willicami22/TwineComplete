import type { Metadata, Viewport } from "next"
import { Inter } from "next/font/google"
import { Auth0Provider } from "@auth0/nextjs-auth0/client"
import { Toaster } from "sonner"
import UserSync from "@/components/UserSync"
import "./globals.css"

const inter = Inter({ subsets: ["latin"], variable: "--font-sans" })

export const metadata: Metadata = {
  title: "Twine",
  description: "Say what's on your mind. Connect with the world.",
  keywords: ["microblogging", "social", "posts", "twine"],
  openGraph: {
    title: "Twine",
    description: "Say what's on your mind. Connect with the world.",
    type: "website",
  },
}

export const viewport: Viewport = {
  themeColor: "#000000",
  width: "device-width",
  initialScale: 1,
}

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="en" className="bg-background">
      <body className={`${inter.variable} font-sans antialiased`}>
        <Auth0Provider>
          <UserSync />
          {children}
          <Toaster
            theme="dark"
            toastOptions={{
              style: {
                background: "#0f0f0f",
                border: "1px solid #2f3336",
                color: "#ffffff",
              },
            }}
          />
        </Auth0Provider>
      </body>
    </html>
  )
}
