import { z } from "zod";

export const RECEIPT_EXTRACTION_VERSION = "receipt-v3" as const;

export const extractedField = z.object({ value: z.string().nullable(), confidence: z.number().min(0).max(1) }).strict();
export const receiptItem = z.object({
  rawName: z.string().min(1).max(300), normalizedName: z.string().max(300).nullable().optional(),
  brand: z.string().max(200).nullable(), variant: z.string().max(200).nullable(),
  quantity: z.number().positive().max(10_000).default(1), unit: z.string().max(20).nullable().default("item"),
  packageCount: z.number().positive().max(10_000).nullable(), packageSize: z.number().positive().max(10_000_000).nullable(), packageUnit: z.string().max(20).nullable(),
  unitPrice: z.number().min(-10_000_000).max(10_000_000).nullable().optional(), lineTotal: z.number().min(-10_000_000).max(10_000_000).nullable(),
  discount: z.number().nonnegative().max(10_000_000).nullable(), promotion: z.string().max(300).nullable(), weightedProduct: z.boolean(), returnedProduct: z.boolean(),
  depositFee: z.number().nonnegative().max(10_000_000).nullable(), category: z.string().max(100).nullable().optional(), barcode: z.string().max(64).nullable(), confidence: z.number().min(0).max(1),
  sourceImageIndex: z.number().int().min(0).max(5), sourceLineIndex: z.number().int().nonnegative().nullable(), possibleDuplicate: z.boolean(),
}).strict().superRefine((item, context) => { if ((item.lineTotal ?? 0) < 0 && !item.returnedProduct) context.addIssue({ code: "custom", message: "Negative lines must be marked as returns." }); });
export const fieldConfidences = z.object({
  address: z.number().min(0).max(1), purchaseTime: z.number().min(0).max(1), currency: z.number().min(0).max(1), subtotal: z.number().min(0).max(1), tax: z.number().min(0).max(1),
  discount: z.number().min(0).max(1), total: z.number().min(0).max(1), loyaltyIdentifier: z.number().min(0).max(1), receiptNumber: z.number().min(0).max(1), paymentMethodCategory: z.number().min(0).max(1),
}).strict();
export const documentOverlapAssessment = z.object({
  firstImageIndex: z.number().int().min(0).max(4), secondImageIndex: z.number().int().min(1).max(5),
  overlapDetected: z.boolean().nullable(), confidence: z.number().min(0).max(1),
}).strict().superRefine((pair, context) => {
  if (pair.secondImageIndex !== pair.firstImageIndex + 1) context.addIssue({ code: "custom", message: "Only adjacent source pages can form an overlap pair." });
});
export const documentCoverage = z.object({
  sourceCount: z.number().int().min(1).max(6), topVisible: z.boolean().nullable(), bottomVisible: z.boolean().nullable(),
  multipleReceiptsDetected: z.boolean().nullable(), confidence: z.number().min(0).max(1), overlapPairs: z.array(documentOverlapAssessment).max(5),
}).strict().superRefine((coverage, context) => {
  if (coverage.overlapPairs.some(pair => pair.secondImageIndex >= coverage.sourceCount)) context.addIssue({ code: "custom", message: "Overlap pair exceeds the declared source count." });
  const uniquePairs = new Set(coverage.overlapPairs.map(pair => `${pair.firstImageIndex}:${pair.secondImageIndex}`));
  if (uniquePairs.size !== coverage.overlapPairs.length) context.addIssue({ code: "custom", message: "Overlap pairs must be unique." });
});
export const receiptExtraction = z.object({
  merchant: extractedField, merchantRawName: z.string().max(300).nullable(), address: z.string().max(500).nullable(), purchaseDate: extractedField, purchaseTime: z.string().max(30).nullable(),
  currency: z.string().regex(/^[A-Z]{3}$/).nullable().default("EUR"), subtotal: z.number().nonnegative().nullable().optional(), tax: z.number().nullable().optional(), discount: z.number().nonnegative().nullable().optional(),
  total: z.number().min(-10_000_000).max(10_000_000).nullable(), loyaltyIdentifier: z.string().max(100).nullable(), receiptNumber: z.string().max(100).nullable(),
  paymentMethodCategory: z.enum(["cash", "card", "mobile", "voucher", "bank_transfer", "other"]).nullable(), items: z.array(receiptItem).min(1).max(250),
  warnings: z.array(z.string().max(300)).max(30).default([]), fieldConfidences, documentCoverage, extractionVersion: z.literal(RECEIPT_EXTRACTION_VERSION),
}).strict();
export type ReceiptExtraction = z.infer<typeof receiptExtraction>;

const credentialsInput = z.object({ email: z.string().email().max(254).transform(v => v.toLowerCase()), password: z.string().min(12).max(128) }).strict();
export const loginInput = credentialsInput;
export const registerInput = credentialsInput.extend({ legalVersion: z.string().min(1).max(100) }).strict();
export const refreshInput = z.object({ refreshToken: z.string().min(32).max(500) }).strict();
export const syncSnapshot = z.object({ schemaVersion: z.literal(3), deviceId: z.string().uuid(), revision: z.number().int().nonnegative(), updatedAt: z.string().datetime(), payload: z.record(z.string(), z.unknown()) }).strict();
export const telemetryBatch = z.object({ events: z.array(z.object({ id: z.string().uuid(), type: z.enum(["metric", "crash"]), name: z.string().regex(/^[a-z0-9_.-]{1,80}$/), occurredAt: z.string().datetime(), attributes: z.record(z.string(), z.union([z.string().max(200), z.number(), z.boolean()])).default({}) }).strict()).max(100) }).strict();

export const RECEIPT_JSON_SCHEMA = {
  type: "object", additionalProperties: false,
  required: ["merchant", "merchantRawName", "address", "purchaseDate", "purchaseTime", "currency", "subtotal", "tax", "discount", "total", "loyaltyIdentifier", "receiptNumber", "paymentMethodCategory", "items", "warnings", "fieldConfidences", "documentCoverage", "extractionVersion"],
  properties: {
    merchant: { type: "object", additionalProperties: false, required: ["value", "confidence"], properties: { value: { type: ["string", "null"] }, confidence: { type: "number", minimum: 0, maximum: 1 } } },
    merchantRawName: { type: ["string", "null"] }, address: { type: ["string", "null"] },
    purchaseDate: { type: "object", additionalProperties: false, required: ["value", "confidence"], properties: { value: { type: ["string", "null"] }, confidence: { type: "number", minimum: 0, maximum: 1 } } },
    purchaseTime: { type: ["string", "null"] }, currency: { type: ["string", "null"] }, subtotal: { type: ["number", "null"] }, tax: { type: ["number", "null"] }, discount: { type: ["number", "null"] }, total: { type: ["number", "null"] },
    loyaltyIdentifier: { type: ["string", "null"] }, receiptNumber: { type: ["string", "null"] }, paymentMethodCategory: { type: ["string", "null"], enum: ["cash", "card", "mobile", "voucher", "bank_transfer", "other", null] },
    items: { type: "array", maxItems: 250, items: { type: "object", additionalProperties: false, required: ["rawName", "normalizedName", "brand", "variant", "quantity", "unit", "packageCount", "packageSize", "packageUnit", "unitPrice", "lineTotal", "discount", "promotion", "weightedProduct", "returnedProduct", "depositFee", "category", "barcode", "confidence", "sourceImageIndex", "sourceLineIndex", "possibleDuplicate"], properties: {
      rawName: { type: "string" }, normalizedName: { type: ["string", "null"] }, brand: { type: ["string", "null"] }, variant: { type: ["string", "null"] }, quantity: { type: "number" }, unit: { type: ["string", "null"] },
      packageCount: { type: ["number", "null"] }, packageSize: { type: ["number", "null"] }, packageUnit: { type: ["string", "null"] }, unitPrice: { type: ["number", "null"] }, lineTotal: { type: ["number", "null"] },
      discount: { type: ["number", "null"] }, promotion: { type: ["string", "null"] }, weightedProduct: { type: "boolean" }, returnedProduct: { type: "boolean" }, depositFee: { type: ["number", "null"] },
      category: { type: ["string", "null"] }, barcode: { type: ["string", "null"] }, confidence: { type: "number", minimum: 0, maximum: 1 }, sourceImageIndex: { type: "integer", minimum: 0, maximum: 5 }, sourceLineIndex: { type: ["integer", "null"] }, possibleDuplicate: { type: "boolean" }
    } } },
    warnings: { type: "array", items: { type: "string" } },
    fieldConfidences: { type: "object", additionalProperties: false, required: ["address", "purchaseTime", "currency", "subtotal", "tax", "discount", "total", "loyaltyIdentifier", "receiptNumber", "paymentMethodCategory"], properties: Object.fromEntries(["address", "purchaseTime", "currency", "subtotal", "tax", "discount", "total", "loyaltyIdentifier", "receiptNumber", "paymentMethodCategory"].map(key => [key, { type: "number", minimum: 0, maximum: 1 }])) },
    documentCoverage: { type: "object", additionalProperties: false, required: ["sourceCount", "topVisible", "bottomVisible", "multipleReceiptsDetected", "confidence", "overlapPairs"], properties: {
      sourceCount: { type: "integer", minimum: 1, maximum: 6 }, topVisible: { type: ["boolean", "null"] }, bottomVisible: { type: ["boolean", "null"] },
      multipleReceiptsDetected: { type: ["boolean", "null"] }, confidence: { type: "number", minimum: 0, maximum: 1 },
      overlapPairs: { type: "array", maxItems: 5, items: { type: "object", additionalProperties: false, required: ["firstImageIndex", "secondImageIndex", "overlapDetected", "confidence"], properties: {
        firstImageIndex: { type: "integer", minimum: 0, maximum: 4 }, secondImageIndex: { type: "integer", minimum: 1, maximum: 5 }, overlapDetected: { type: ["boolean", "null"] }, confidence: { type: "number", minimum: 0, maximum: 1 }
      } } }
    } },
    extractionVersion: { type: "string", enum: [RECEIPT_EXTRACTION_VERSION] }
  }
} as const;
