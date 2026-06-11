import 'reflect-metadata';
import { DataSource } from 'typeorm';
import dotenv from 'dotenv';
import { Aluno } from '../entities/Aluno';
import { Empresa } from '../entities/Empresa';
import { Vaga } from '../entities/Vaga';
import { Candidatura } from '../entities/Candidatura';
import { Notificacao } from '../entities/Notificacao';
import { CreateAlunosTable1700000000000 } from '../migrations/1700000000000-CreateAlunosTable';
import { CreateEmpresasTable1700000000001 } from '../migrations/1700000000001-CreateEmpresasTable';
import { CreateVagasTable1700000000002 } from '../migrations/1700000000002-CreateVagasTable';
import { CreateCandidaturasTable1700000000003 } from '../migrations/1700000000003-CreateCandidaturasTable';
import { CreateNotificacoesTable1700000000004 } from '../migrations/1700000000004-CreateNotificacoesTable';

dotenv.config();

export const AppDataSource = new DataSource({
  type: 'mysql',
  host: process.env.DB_HOST || 'localhost',
  port: Number(process.env.DB_PORT) || 3306,
  username: process.env.DB_USER || 'root',
  password: process.env.DB_PASS || '',
  database: process.env.DB_NAME || 'portal_estagios',
  entities: [Aluno, Empresa, Vaga, Candidatura, Notificacao],
  migrations: [
    CreateAlunosTable1700000000000,
    CreateEmpresasTable1700000000001,
    CreateVagasTable1700000000002,
    CreateCandidaturasTable1700000000003,
    CreateNotificacoesTable1700000000004,
  ],
  synchronize: false,
  logging: process.env.NODE_ENV === 'development',
});
