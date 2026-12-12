'use client';

import { ReactNode } from 'react';
import { Element } from 'react-scroll';

export const ScrollElement = ({
  children,
  name,
}: {
  children: ReactNode;
  name: string;
}) => {
  return <Element name={name}>{children}</Element>;
};
