import { revalidatePath } from 'next/cache';
import { NextRequest, NextResponse } from 'next/server';

import {
  getLegalPageRevalidatePath,
  isLegalPageRevalidateSecretValid,
} from '../../../../cms/legalPageRevalidateConfig';

type LegalPageRevalidatePayload = {
  preview?: unknown;
  secret?: unknown;
  slug?: unknown;
};

export const dynamic = 'force-dynamic';
export const runtime = 'nodejs';

const readString = (value: unknown) =>
  typeof value === 'string' ? value.trim() : undefined;

const readBoolean = (value: unknown) => value === true || value === 'true';

const readJsonPayload = async (
  request: NextRequest
): Promise<LegalPageRevalidatePayload> => {
  const contentType = request.headers.get('content-type') || '';

  if (!contentType.includes('application/json')) {
    return {};
  }

  try {
    return (await request.json()) as LegalPageRevalidatePayload;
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

async function revalidateLegalPage(request: NextRequest) {
  const payload = await readJsonPayload(request);
  const searchParams = request.nextUrl.searchParams;
  const slug = readString(payload.slug) || searchParams.get('slug')?.trim();
  const preview =
    readBoolean(payload.preview) || searchParams.get('preview') === 'true';
  const secret =
    request.headers.get('x-legal-page-revalidate-secret') ||
    request.headers.get('x-revalidate-secret') ||
    readBearerToken(request) ||
    readString(payload.secret) ||
    searchParams.get('secret');

  if (!slug) {
    return NextResponse.json(
      { error: 'Missing legal page slug to revalidate.' },
      { status: 400 }
    );
  }

  if (!isLegalPageRevalidateSecretValid(secret)) {
    return NextResponse.json(
      { error: 'Invalid legal page revalidate secret.' },
      { status: 401 }
    );
  }

  const path = getLegalPageRevalidatePath({ preview, slug });
  revalidatePath(path);

  return NextResponse.json({
    path,
    revalidated: true,
  });
}

export async function GET(request: NextRequest) {
  return revalidateLegalPage(request);
}

export async function POST(request: NextRequest) {
  return revalidateLegalPage(request);
}
