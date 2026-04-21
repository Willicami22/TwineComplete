'use server';

import { getSession } from '@/lib/auth';

const API_URL = process.env.NEXT_PUBLIC_API_URL;

export async function GET(req: Request) {
  try {
    const { searchParams } = new URL(req.url);
    const params = new URLSearchParams();
    
    if (searchParams.has('userId')) {
      params.set('userId', searchParams.get('userId')!);
    }
    if (searchParams.has('page')) {
      params.set('page', searchParams.get('page')!);
    }

    const response = await fetch(`${API_URL}/api/posts?${params}`, {
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      return Response.json(
        { error: 'Failed to fetch posts' },
        { status: response.status }
      );
    }

    const posts = await response.json();
    return Response.json(posts);
  } catch (error) {
    console.error('Posts API error:', error);
    return Response.json(
      { error: 'Internal server error' },
      { status: 500 }
    );
  }
}

export async function POST(req: Request) {
  try {
    const session = await getSession();
    if (!session) {
      return Response.json({ error: 'Unauthorized' }, { status: 401 });
    }

    const body = await req.json();

    const response = await fetch(`${API_URL}/api/posts`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${session.accessToken}`,
      },
      body: JSON.stringify(body),
    });

    if (!response.ok) {
      return Response.json(
        { error: 'Failed to create post' },
        { status: response.status }
      );
    }

    const post = await response.json();
    return Response.json(post);
  } catch (error) {
    console.error('Create post error:', error);
    return Response.json(
      { error: 'Internal server error' },
      { status: 500 }
    );
  }
}
