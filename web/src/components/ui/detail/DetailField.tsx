import { Grid, GridColProps, Text } from '@mantine/core';
import { isValidElement } from 'react';

interface DetailFieldProps {
  label: string;
  value: React.ReactNode;
  span?: GridColProps['span'];
}

export function DetailField({ label, value, span = 4 }: DetailFieldProps) {
  const isEmpty = value === undefined || value === null || value === '';

  return (
    <Grid.Col span={span}>
      <Text size="sm" c="dimmed">
        {label}
      </Text>
      {isEmpty ? (
        <Text size="sm">-</Text>
      ) : isValidElement(value) ? (
        value
      ) : (
        <Text size="sm" component="div">
          {value}
        </Text>
      )}
    </Grid.Col>
  );
}
