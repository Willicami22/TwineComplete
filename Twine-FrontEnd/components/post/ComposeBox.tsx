"use client"

import { useState, useRef } from "react"
import { useUser } from "@auth0/nextjs-auth0/client"
import { toast } from "sonner"
import { ImageIcon, X } from "lucide-react"
import { createPost } from "@/lib/api"
import type { StreamEntry } from "@/lib/types"

interface ComposeBoxProps {
  onNewPost?: (post: StreamEntry) => void
}

const MAX_CHARS = 140

function Avatar({
  avatarUrl,
  username,
}: {
  avatarUrl?: string | null
  username: string
}) {
  const initials = (username ?? "")
    .split(/[\s_@]/)
    .slice(0, 2)
    .map((w) => w[0]?.toUpperCase() ?? "")
    .join("")

  if (avatarUrl) {
    return (
      <img
        src={avatarUrl}
        alt={username}
        className="w-10 h-10 rounded-full object-cover flex-shrink-0"
      />
    )
  }
  return (
    <div className="w-10 h-10 rounded-full bg-[#1d9bf0] flex items-center justify-center flex-shrink-0 text-white font-semibold text-sm select-none">
      {initials || "?"}
    </div>
  )
}

export default function ComposeBox({ onNewPost }: ComposeBoxProps) {
  const { user, isLoading } = useUser()
  const [content, setContent] = useState("")
  const [imageUrl, setImageUrl] = useState("")
  const [showImageInput, setShowImageInput] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const textareaRef = useRef<HTMLTextAreaElement>(null)

  const remaining = MAX_CHARS - content.length
  const isOverLimit = remaining < 0
  const isEmpty = content.trim().length === 0
  const canSubmit = !isEmpty && !isOverLimit && !submitting

  const circleRadius = 14
  const circumference = 2 * Math.PI * circleRadius
  const fraction = Math.min(content.length / MAX_CHARS, 1)
  const strokeDashoffset = circumference * (1 - fraction)

  async function getToken(): Promise<string | null> {
    try {
      const res = await fetch("/api/auth/token")
      if (!res.ok) return null
      const data = await res.json()
      return data.token ?? null
    } catch {
      return null
    }
  }

  async function handleSubmit() {
    if (!canSubmit) return
    setSubmitting(true)
    try {
      const token = await getToken()
      if (!token) {
        toast.error("Please sign in to post")
        return
      }
      const files =
        imageUrl.trim()
          ? [{ url: imageUrl.trim(), type: "image" }]
          : []

      await createPost(token, { postContent: content.trim(), files })

      // Optimistic new post entry for the feed
      const optimistic: StreamEntry = {
        postId: `temp-${Date.now()}`,
        postContent: content.trim(),
        date: new Date().toISOString(),
        likeCount: 0,
        commentCount: 0,
        files,
        userId: user?.sub ?? "",
        username:
          (user?.nickname as string) ??
          (user?.name as string) ??
          "You",
        avatarUrl: (user?.picture as string) ?? null,
      }
      onNewPost?.(optimistic)
      setContent("")
      setImageUrl("")
      setShowImageInput(false)
      toast.success("Posted!")
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : "Failed to post"
      toast.error(message)
    } finally {
      setSubmitting(false)
    }
  }

  if (isLoading) return (
    <div className="border-b border-[#2f3336] px-4 py-3 animate-pulse">
      <div className="flex gap-3">
        <div className="w-10 h-10 rounded-full bg-[#2f3336] flex-shrink-0" />
        <div className="flex-1 space-y-2 pt-1">
          <div className="h-4 bg-[#2f3336] rounded w-full" />
          <div className="h-4 bg-[#2f3336] rounded w-2/3" />
        </div>
      </div>
    </div>
  )
  if (!user) return null

  return (
    <div className="border-b border-[#2f3336] px-4 py-3">
      <div className="flex gap-3">
        <Avatar
          avatarUrl={user.picture as string | null}
          username={(user.nickname as string) ?? (user.name as string) ?? "You"}
        />
        <div className="flex-1 min-w-0">
          <textarea
            ref={textareaRef}
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="What's happening?"
            rows={3}
            className="w-full bg-transparent text-foreground text-lg placeholder:text-[#71767b] resize-none focus:outline-none leading-relaxed"
          />

          {showImageInput && (
            <div className="flex items-center gap-2 mt-2">
              <input
                type="url"
                value={imageUrl}
                onChange={(e) => setImageUrl(e.target.value)}
                placeholder="Paste an image URL…"
                className="flex-1 bg-[#1a1a1a] border border-[#2f3336] rounded-lg px-3 py-1.5 text-sm text-foreground placeholder:text-[#71767b] focus:outline-none focus:border-[#1d9bf0]"
              />
              <button
                onClick={() => {
                  setImageUrl("")
                  setShowImageInput(false)
                }}
                className="text-[#71767b] hover:text-foreground p-1"
                aria-label="Remove image"
              >
                <X size={16} />
              </button>
            </div>
          )}

          {imageUrl && (
            <img
              src={imageUrl}
              alt="Preview"
              className="mt-3 rounded-2xl border border-[#2f3336] max-h-48 object-cover"
              onError={() => {}}
            />
          )}

          <div className="flex items-center justify-between mt-3 pt-3 border-t border-[#2f3336]">
            <div className="flex items-center gap-1">
              <button
                onClick={() => setShowImageInput(!showImageInput)}
                aria-label="Add image"
                className="p-2 rounded-full text-[#1d9bf0] hover:bg-[#1d9bf0]/10 transition-colors"
              >
                <ImageIcon size={18} />
              </button>
            </div>

            <div className="flex items-center gap-3">
              {/* Character count circle */}
              <div className="relative w-8 h-8 flex items-center justify-center">
                <svg
                  className="-rotate-90"
                  width="32"
                  height="32"
                  viewBox="0 0 32 32"
                >
                  <circle
                    cx="16"
                    cy="16"
                    r={circleRadius}
                    fill="none"
                    stroke="#2f3336"
                    strokeWidth="2.5"
                  />
                  <circle
                    cx="16"
                    cy="16"
                    r={circleRadius}
                    fill="none"
                    stroke={isOverLimit ? "#f4212e" : remaining <= 20 ? "#ffd400" : "#1d9bf0"}
                    strokeWidth="2.5"
                    strokeDasharray={circumference}
                    strokeDashoffset={strokeDashoffset}
                    strokeLinecap="round"
                  />
                </svg>
                {remaining <= 20 && (
                  <span
                    className={`absolute text-[10px] font-semibold ${
                      isOverLimit ? "text-[#f4212e]" : "text-[#71767b]"
                    }`}
                  >
                    {remaining}
                  </span>
                )}
              </div>

              <button
                onClick={handleSubmit}
                disabled={!canSubmit}
                className="px-5 py-2 rounded-full bg-[#1d9bf0] hover:bg-[#1a8cd8] text-white font-bold text-sm disabled:opacity-40 transition-colors"
              >
                {submitting ? "Posting…" : "Post"}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
