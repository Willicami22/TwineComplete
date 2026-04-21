'use server';

import { getSession } from '@/lib/auth';

const API_URL = process.env.NEXT_PUBLIC_API_URL;

export async function GET(req: Request) {
  try {
    const { searchParams } = new URL(req.url);
    const query = searchParams.get('q');
    const userId = searchParams.get('id');

    let url = `${API_URL}/api/users`;
    if (query) {
      url += `?search=${encodeURIComponent(query)}`;
    } else if (userId) {
      url += `/${userId}`;
    }

    const response = await fetch(url, {
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      return Response.json(
        { error: 'Failed to fetch users' },
        { status: response.status }
      );
    }

    const users = await response.json();
    return Response.json(users);
  } catch (error) {
    console.error('Users API error:', error);
    return Response.json(
      { error: 'Internal server error' },
      { status: 500 }
    );
  }
}
