import React from 'react';
import { Title, Text } from '@mantine/core';
import { IconArrowRight } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import classes from './MinistryCard.module.css';
import type { MinistryViewResponse } from '../types';

interface MinistryCardProps {
  ministry: MinistryViewResponse;
}

export const MinistryCard: React.FC<MinistryCardProps> = ({ ministry }) => {
  return (
    <Link to={"/ministerios/$ministryId" as "/"} params={{ ministryId: ministry.id } as Record<string, string>} className={classes.card}>
      <div 
        className={classes.image} 
        style={{ backgroundImage: `url(${ministry.imageUrl || '/placeholder-ministry.jpg'})` }}
      />
      <div className={classes.overlay} />
      
      <div className={classes.content}>
        <Title className={classes.title} order={3}>
          {ministry.name}
        </Title>
        
        <Text className={classes.description}>
          {ministry.description}
        </Text>
        
        <div className={classes.footer}>
          Ver mais informações <IconArrowRight size={16} stroke={2.5} />
        </div>
      </div>
    </Link>
  );
};
