// MongoDB initialization script for OSHapp medical certificates
// This script creates the database and user with proper security

// Switch to the certificates database
db = db.getSiblingDB('oshapp_certificates');

// Create a dedicated user for the application with limited privileges
db.createUser({
  user: 'oshapp_user',
  pwd: 'oshapp_cert_password_2024',
  roles: [
    {
      role: 'readWrite',
      db: 'oshapp_certificates'
    }
  ]
});

// Create collections with proper indexes
db.createCollection('medical_certificates');

// Create indexes for better performance and security
db.medical_certificates.createIndex({ "visitRequestId": 1 });
db.medical_certificates.createIndex({ "employeeId": 1 });
db.medical_certificates.createIndex({ "uploadedAt": 1 });
db.medical_certificates.createIndex({ "uploadedBy": 1 });

// Create a collection for certificate metadata
db.createCollection('certificate_metadata');

// Create indexes for metadata
db.certificate_metadata.createIndex({ "visitRequestId": 1 });
db.certificate_metadata.createIndex({ "employeeId": 1 });

print('MongoDB initialized successfully for OSHapp medical certificates');
print('Database: oshapp_certificates');
print('User: oshapp_user');
print('Collections: medical_certificates, certificate_metadata');
