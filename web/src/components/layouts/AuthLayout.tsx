// components/layout/AuthLayout.tsx
import { Image, Text, Title } from '@mantine/core';
import { IconScale } from '@tabler/icons-react';
import classes from './AuthLayout.module.css';

interface AuthLayoutProps {
  children: React.ReactNode;
}

export function AuthLayout({ children }: AuthLayoutProps) {
  return (
    <div className={classes.wrapper}>
      <div className={classes.brandPanel}>
        <Image
          src="/logo-texto.png"
          alt="Balança da Justiça"
          mx="auto"
          mb="md"
          radius="md"
        />
      </div>

      <div className={classes.formPanel}>
        <div className={classes.formContent}>{children}</div>
      </div>
    </div>
  );
}
