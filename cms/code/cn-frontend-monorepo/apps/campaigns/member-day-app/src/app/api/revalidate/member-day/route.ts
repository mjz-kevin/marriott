import { revalidatePath } from 'next/cache';
import { NextRequest, NextResponse } from 'next/server';
import {
  getMemberDayRevalidatePath,
  isMemberDayRevalidateSecretValid,
} from '../../../../cms/memberDayRevalidateConfig';

type MemberDayRevalidatePayload = {
  preview?: unknown;
  secret?: unknown;
};

export const dynamic = 'force-dynamic';
export const runtime = 'nodejs';

const readString = (value: unknown) =>
  typeof value === 'string' ? value.trim() : undefined;

const readBoolean = (value: unknown) => value === true || value === 'true';

const readJsonPayload = async (
  request: NextRequest
): Promise<MemberDayRevalidatePayload> => {
  const contentType = request.headers.get('content-type') || '';

  if (!contentType.includes('application/json')) {
    return {};
  }

  try {
    return (await request.json()) as MemberDayRevalidatePayload;
  } catch {
    return {};
  }
};

const readBearerToken = (request: NextRequest) => {
  const authorization = request.headers.get('authorization');

  if (!authorization?.startsWith('Bearer ')) {
    return undefined;
  }

  return authorization.slice('Bearer '.length).trim();
};

async function revalidateMemberDay(request: NextRequest) {
  const payload = await readJsonPayload(request);
  const searchParams = request.nextUrl.searchParams;
  const preview =
    readBoolean(payload.preview) || searchParams.get('preview') === 'true';
  const secret =
    request.headers.get('x-member-day-revalidate-secret') ||
    request.headers.get('x-revalidate-secret') ||
    readBearerToken(request) ||
    readString(payload.secret) ||
    searchParams.get('secret');

  if (!isMemberDayRevalidateSecretValid(secret)) {
    return NextResponse.json(
      { error: 'Invalid member-day revalidate secret.' },
      { status: 401 }
    );
  }

  const path = getMemberDayRevalidatePath({ preview });
  revalidatePath(path);

  return NextResponse.json({
    path,
    revalidated: true,
  });
}

export async function GET(request: NextRequest) {
  return revalidateMemberDay(request);
}

export async function POST(request: NextRequest) {
  return revalidateMemberDay(request);
}
