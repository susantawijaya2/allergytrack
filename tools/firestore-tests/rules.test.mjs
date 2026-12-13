import { readFile } from 'node:fs/promises';
import { before, after, beforeEach, test } from 'node:test';
import {
  initializeTestEnvironment, assertSucceeds, assertFails,
} from '@firebase/rules-unit-testing';
import {
  doc, collection, setDoc, getDoc, getDocs, deleteDoc, serverTimestamp, Timestamp,
} from 'firebase/firestore';

let env;
const recordId = '8a5eb468-1111-4444-9999-549f4d937022';
const firstMutation = '035e3c26-1111-4444-8888-4cb2cb8838e6';
const nextMutation = '98f9214c-2222-4444-9999-cd1fe1ec4377';
const path = `users/alice/records/${recordId}`;
const record = (changes = {}) => ({
  tanggalPaparan: '13 Des 2026', jamMakan: '08:00', namaMakanan: 'Roti telur',
  kategoriKeluhan: 'Kulit', jamKeluhan: '08:30', tindakan: 'Istirahat',
  catatanTambahan: 'Data simulasi', mutationId: firstMutation,
  remoteRevision: 1, deleted: false, updatedAt: serverTimestamp(), ...changes,
});
const tombstone = () => record({
  tanggalPaparan: '', jamMakan: '', namaMakanan: '', kategoriKeluhan: '',
  jamKeluhan: '', tindakan: '', catatanTambahan: '', deleted: true,
  mutationId: nextMutation, remoteRevision: 2,
});
const alice = () => env.authenticatedContext('alice').firestore();
const bob = () => env.authenticatedContext('bob').firestore();

before(async () => {
  const host = process.env.FIRESTORE_EMULATOR_HOST;
  if (!host || !/^(127\.0\.0\.1|localhost):\d+$/.test(host)) {
    throw new Error('These tests require the local Firestore emulator. Run npm test.');
  }
  env = await initializeTestEnvironment({
    projectId: 'demo-allergytrack',
    firestore: {
      host: host.split(':')[0], port: Number(host.split(':')[1]),
      rules: await readFile(new URL('../../firestore.rules', import.meta.url), 'utf8'),
    },
  });
});
beforeEach(async () => { await env.clearFirestore(); });
after(async () => { await env?.cleanup(); });

test('owner can create, read, list and revise their record', async () => {
  const db = alice();
  await assertSucceeds(setDoc(doc(db, path), record()));
  await assertSucceeds(getDoc(doc(db, path)));
  await assertSucceeds(getDocs(collection(db, 'users/alice/records')));
  await assertSucceeds(setDoc(doc(db, path), record({
    namaMakanan: 'Roti tanpa telur', remoteRevision: 2, mutationId: nextMutation,
  })));
});

test('another account and signed-out users cannot read or write owner data', async () => {
  await setDoc(doc(alice(), path), record());
  for (const db of [bob(), env.unauthenticatedContext().firestore()]) {
    await assertFails(getDoc(doc(db, path)));
    await assertFails(getDocs(collection(db, 'users/alice/records')));
    await assertFails(setDoc(doc(db, path), record({ remoteRevision: 2 })));
    await assertFails(setDoc(doc(db, `users/alice/records/${'b'.repeat(32)}`), record()));
  }
});

test('create must begin at revision one and update must advance exactly once', async () => {
  const db = alice();
  await assertFails(setDoc(doc(db, path), record({ remoteRevision: 2 })));
  await setDoc(doc(db, path), record());
  for (const remoteRevision of [0, 1, 3, 1.5]) {
    await assertFails(setDoc(doc(db, path), record({ remoteRevision })));
  }
});

test('unknown or missing fields, invalid types and invalid IDs are rejected', async () => {
  const db = alice();
  await assertFails(setDoc(doc(db, path), record({ ownerUid: 'alice' })));
  const missing = record();
  delete missing.namaMakanan;
  await assertFails(setDoc(doc(db, path), missing));
  await assertFails(setDoc(doc(db, path), record({ tindakan: 7 })));
  await assertFails(setDoc(doc(db, path), record({ mutationId: '' })));
  await assertFails(setDoc(doc(db, path), record({ mutationId: '-'.repeat(32) })));
  await assertFails(setDoc(doc(db, 'users/alice/records/invalid'), record()));
  await assertFails(setDoc(doc(db, `users/alice/records/${'-'.repeat(32)}`), record()));
});

test('updatedAt must be the server commit time', async () => {
  const db = alice();
  await assertFails(setDoc(doc(db, path), record({ updatedAt: Timestamp.fromMillis(0) })));
  await assertSucceeds(setDoc(doc(db, path), record()));
});

test('deletion wipes content and tombstones cannot be edited or resurrected', async () => {
  const db = alice();
  await setDoc(doc(db, path), record());
  await assertFails(setDoc(doc(db, path), record({ deleted: true, remoteRevision: 2 })));
  await assertSucceeds(setDoc(doc(db, path), tombstone()));
  await assertSucceeds(getDoc(doc(db, path)));
  await assertFails(setDoc(doc(db, path), record({ remoteRevision: 3 })));
  await assertFails(setDoc(doc(db, path), { ...tombstone(), remoteRevision: 3 }));
});

test('a record deleted before its first upload can start as a revision-one tombstone', async () => {
  const db = alice();
  await assertSucceeds(setDoc(doc(db, `users/alice/records/${'c'.repeat(32)}`), {
    ...tombstone(), remoteRevision: 1,
  }));
});

test('physical deletes and paths outside the private records collection are denied', async () => {
  const db = alice();
  await setDoc(doc(db, path), record());
  await assertFails(deleteDoc(doc(db, path)));
  await assertFails(setDoc(doc(db, 'public/test'), { value: true }));
  await assertFails(getDoc(doc(db, 'users/alice')));
});
