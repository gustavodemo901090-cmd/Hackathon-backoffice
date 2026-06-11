import { Router } from 'express';
import { NotificacaoController } from '../controllers/NotificacaoController';

const router = Router();

router.get('/', NotificacaoController.findAll);
router.patch('/:id/lida', NotificacaoController.marcarComoLida);

export default router;
