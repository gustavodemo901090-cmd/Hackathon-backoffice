import { Router } from 'express';
import { EmpresaController } from '../controllers/EmpresaController';
import { validateSchema } from '../middlewares/validateSchema';
import { createEmpresaSchema, updateEmpresaSchema } from '../schemas/empresaSchema';

const router = Router();

router.post('/', validateSchema(createEmpresaSchema), EmpresaController.create);
router.get('/', EmpresaController.findAll);
router.get('/:id', EmpresaController.findById);
router.put('/:id', validateSchema(updateEmpresaSchema), EmpresaController.update);
router.delete('/:id', EmpresaController.delete);
router.patch('/:id/aprovar', EmpresaController.aprovar);
router.patch('/:id/bloquear', EmpresaController.bloquear);

export default router;
