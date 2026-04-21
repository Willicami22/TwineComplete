"use client"

import { Calendar } from "lucide-react"
import { format } from "date-fns"
import PostCard from "@/components/post/PostCard"
import type { UserResponse, StreamEntry } from "@/lib/types"

interface ProfileViewProps {
  user: UserResponse
  posts: StreamEntry[]
}

function Avatar({ user }: { user: UserResponse }) {
  const initials = user.username
    .split(/[\s_@]/)
    .slice(0, 2)
    .map((w) => w[0]?.toUpperCase() ?? "")
    .join("")

  if (user.avatarUrl) {
    return (
      <img
        src={user.avatarUrl}
        alt={`${user.username}'s avatar`}
        className="w-20 h-20 rounded-full border-4 border-black object-cover"
      />
    )
  }
  return (
    <div className="w-20 h-20 rounded-full bg-[#1d9bf0] border-4 border-black flex items-center justify-center text-white text-2xl font-bold select-none">
      {initials || "?"}
    </div>
  )
}

export default function ProfileView({ user, posts }: ProfileViewProps) {
  const joinedDate = (() => {
    if (!user.createdAt) return null
    try {
      return format(new Date(user.createdAt), "MMMM yyyy")
    } catch {
      return null
    }
  })()

  return (
    <div>
      {/* Header banner */}
      <div className="h-32 bg-[#333639]" aria-hidden />

      {/* Avatar + info */}
      <div className="px-4 pb-4">
        <div className="-mt-12 mb-3">
          <Avatar user={user} />
        </div>

        <h1 className="text-xl font-bold text-foreground leading-tight">
          {user.username}
        </h1>
        <p className="text-[#71767b] text-sm">{user.email}</p>

        {joinedDate && (
          <div className="flex items-center gap-1.5 mt-2 text-[#71767b] text-sm">
            <Calendar size={14} />
            <span>Joined {joinedDate}</span>
          </div>
        )}

        <div className="flex items-center gap-4 mt-3 text-sm">
          <span className="text-foreground font-bold">
            {posts.length}
          </span>
          <span className="text-[#71767b]">Posts</span>
        </div>
      </div>

      {/* Posts tab header */}
      <div className="border-b border-[#2f3336]">
        <div className="px-4">
          <button className="py-4 text-sm font-bold text-foreground border-b-2 border-[#1d9bf0]">
            Posts
          </button>
        </div>
      </div>

      {/* Posts */}
      {posts.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-16 px-4 text-center">
          <p className="text-[#71767b] text-lg font-bold">No posts yet</p>
          <p className="text-[#71767b] text-sm mt-1">
            When you post, your posts will appear here.
          </p>
        </div>
      ) : (
        posts.map((post) => (
          <PostCard key={post.postId} {...post} />
        ))
      )}
    </div>
  )
}
