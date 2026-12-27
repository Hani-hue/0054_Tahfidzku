const express = require('express');
const router = express.Router();
const ustadzController = require('../controllers/ustadzController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, requireRole('ADMIN', 'USTADZ'), ustadzController.getAllUstadz);
router.get('/:id', verifyToken, requireRole('ADMIN', 'USTADZ'), ustadzController.getUstadzById);
router.post('/', verifyToken, requireRole('ADMIN'), ustadzController.createUstadz);
router.post('/import-csv', verifyToken, requireRole('ADMIN'), ustadzController.importCsvUstadz);
router.put('/:id', verifyToken, requireRole('ADMIN'), ustadzController.updateUstadz);
router.delete('/:id', verifyToken, requireRole('ADMIN'), ustadzController.deleteUstadz);

module.exports = router;
