import { Router } from 'express';
import { CandidaturaController } from '../controllers/CandidaturaController';
import { validateSchema } from '../middlewares/validateSchema';
import { createCandidaturaSchema, updateCandidaturaSchema } from '../schemas/candidaturaSchema';

const router = Router();

router.post('/', validateSchema(createCandidaturaSchema), CandidaturaController.create);
router.get('/', CandidaturaController.findAll);
router.get('/:id', CandidaturaController.findById);
router.put('/:id', validateSchema(updateCandidaturaSchema), CandidaturaController.update);
router.delete('/:id', CandidaturaController.delete);

export default router;
