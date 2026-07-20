import test from "node:test";
import assert from "node:assert/strict";
import { receiptExtraction } from "../src/contracts.js";
import { decryptJson, encryptJson } from "../src/crypto.js";

const coverage = { sourceCount: 2, topVisible: true, bottomVisible: true, multipleReceiptsDetected: false, confidence: .92, overlapPairs: [{ firstImageIndex: 0, secondImageIndex: 1, overlapDetected: true, confidence: .88 }] };

test("strict extraction rejects invented fields and invalid confidence", () => {
  assert.throws(() => receiptExtraction.parse({ merchant: { value: "Store", confidence: 2 }, purchaseDate: { value: null, confidence: .4 }, currency: "EUR", total: 1, items: [], warnings: [], invented: true }));
});
test("receipt-v3 accepts ordered provenance, coverage, weighted lines and explicit returns", () => {
  const value = receiptExtraction.parse({
    merchant: { value: "Willow Market", confidence: .98 }, merchantRawName: "WILLOW MARKET", address: null,
    purchaseDate: { value: "2026-07-15", confidence: .97 }, purchaseTime: "18:30", currency: "EUR", subtotal: 5, tax: null, discount: 1, total: 4,
    loyaltyIdentifier: null, receiptNumber: "42", paymentMethodCategory: "card",
    items: [
      { rawName: "PLATANO 0.500KG", normalizedName: "Banana", brand: null, variant: null, quantity: .5, unit: "kg", packageCount: null, packageSize: .5, packageUnit: "kg", unitPrice: 4, lineTotal: 2, discount: null, promotion: null, weightedProduct: true, returnedProduct: false, depositFee: null, category: "Fruit and vegetables", barcode: null, confidence: .91, sourceImageIndex: 0, sourceLineIndex: 4, possibleDuplicate: false },
      { rawName: "DEVOLUCION ENVASE", normalizedName: "Packaging return", brand: null, variant: null, quantity: 1, unit: "item", packageCount: null, packageSize: null, packageUnit: null, unitPrice: -1, lineTotal: -1, discount: null, promotion: null, weightedProduct: false, returnedProduct: true, depositFee: null, category: "Returns", barcode: null, confidence: .96, sourceImageIndex: 1, sourceLineIndex: 1, possibleDuplicate: false },
    ],
    warnings: [], fieldConfidences: { address: 0, purchaseTime: .8, currency: .99, subtotal: .9, tax: 0, discount: .9, total: .99, loyaltyIdentifier: 0, receiptNumber: .8, paymentMethodCategory: .8 }, documentCoverage: coverage, extractionVersion: "receipt-v3",
  });
  assert.equal(value.items[0]?.weightedProduct, true);
  assert.equal(value.items[1]?.returnedProduct, true);
  assert.equal(value.items[1]?.sourceImageIndex, 1);
});

test("receipt-v3 rejects an unmarked negative return line", () => {
  const item = { rawName: "RETURN", normalizedName: null, brand: null, variant: null, quantity: 1, unit: "item", packageCount: null, packageSize: null, packageUnit: null, unitPrice: -1, lineTotal: -1, discount: null, promotion: null, weightedProduct: false, returnedProduct: false, depositFee: null, category: null, barcode: null, confidence: .9, sourceImageIndex: 0, sourceLineIndex: 1, possibleDuplicate: false };
  assert.throws(() => receiptExtraction.parse({ merchant: { value: "Store", confidence: 1 }, merchantRawName: "STORE", address: null, purchaseDate: { value: null, confidence: 0 }, purchaseTime: null, currency: "EUR", subtotal: null, tax: null, discount: null, total: -1, loyaltyIdentifier: null, receiptNumber: null, paymentMethodCategory: null, items: [item], warnings: [], fieldConfidences: { address: 0, purchaseTime: 0, currency: 1, subtotal: 0, tax: 0, discount: 0, total: 1, loyaltyIdentifier: 0, receiptNumber: 0, paymentMethodCategory: 0 }, documentCoverage: { ...coverage, sourceCount: 1, overlapPairs: [] }, extractionVersion: "receipt-v3" }));
});
test("receipt-v3 rejects non-adjacent overlap claims", () => {
  const invalid = { ...coverage, sourceCount: 3, overlapPairs: [{ firstImageIndex: 0, secondImageIndex: 2, overlapDetected: true, confidence: .9 }] };
  assert.throws(() => receiptExtraction.shape.documentCoverage.parse(invalid));
});
test("sync snapshots are encrypted with authenticated AES-GCM", () => {
  const key = Buffer.alloc(32, 7), value = { receipt: "private" };
  const encrypted = encryptJson(value, key);
  assert.notEqual(encrypted.ciphertext.toString(), JSON.stringify(value));
  assert.deepEqual(decryptJson(encrypted.ciphertext, encrypted.nonce, encrypted.tag, key), value);
  encrypted.ciphertext[0] = encrypted.ciphertext[0]! ^ 1;
  assert.throws(() => decryptJson(encrypted.ciphertext, encrypted.nonce, encrypted.tag, key));
});
