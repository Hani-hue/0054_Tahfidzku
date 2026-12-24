require('dotenv').config();

const JWT_ACCESS_SECRET = process.env.JWT_ACCESS_SECRET;
const JWT_REFRESH_SECRET = process.env.JWT_REFRESH_SECRET;

if (!JWT_ACCESS_SECRET || !JWT_REFRESH_SECRET) {
  throw new Error(
    'JWT_ACCESS_SECRET dan JWT_REFRESH_SECRET wajib diatur di file backend/.env'
  );
}

module.exports = {
  JWT_ACCESS_SECRET,
  JWT_REFRESH_SECRET
};
