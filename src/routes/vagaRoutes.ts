import { Router } from 'express';
import { VagaController } from '../controllers/VagaController';
import { validateSchema } from '../middlewares/validateSchema';
import { createVagaSchema, updateVagaSchema } from '../schemas/vagaSchema';

const router = Router();

// Rotas específicas antes de /:id para evitar conflito de parâmetros
router.get('/ativas', VagaController.findAtivas);
router.get('/empresa/:empresaId', VagaController.findByEmpresa);

router.post('/', validateSchema(createVagaSchema), VagaController.create);
router.get('/', VagaController.findAll);
router.get('/:id', VagaController.findById);
router.put('/:id', validateSchema(updateVagaSchema), VagaController.update);
router.delete('/:id', VagaController.delete);

export default router;
