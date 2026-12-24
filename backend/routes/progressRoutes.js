const express = require('express');
const router = express.Router();
const progressController = require('../controllers/progressController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/santri/:id', verifyToken, progressController.getSantriProgress);
router.get('/halaqah/:id/target-rekap', verifyToken, progressController.getHalaqahProgressReport);
router.get('/perlu-perhatian', verifyToken, requireRole('ADMIN', 'USTADZ'), progressController.getSantriPerluPerhatian);

module.exports = router;
