# AI Usage & Code Review Log — Day 34 (Spring Boot REST & Validation)

## 1. Lab Module Review: Library Members CRUD (7 Copilot Violations Found & Fixed)

Prompt used: *"Generate a Spring Boot CRUD controller, service, entity, and repository for library members."*

| # | AI-Generated Defect | Violation Category | Fix Applied in `Day-34` |
|---:|---|---|---|
| 1 | `MemberController` returned `MemberEntity` directly from `@GetMapping` and accepted `MemberEntity` in `@RequestBody` | Exposed JPA entity as API contract | Introduced immutable DTO records `CreateMemberRequest` and `MemberResponse` in `MemberDtos`. |
| 2 | `@GetMapping("/getMembers")`, `@PostMapping("/createMember")`, `@GetMapping("/deleteMember")` | Action verbs in REST URLs + `GET` performing mutation | Changed to resource nouns `/api/v1/members` (`GET`, `POST`) and `/api/v1/members/{id}` (`DELETE`). |
| 3 | `@Autowired private MemberRepository repo;` inside `MemberController` | Field injection + controller talking straight to repository | Added `MemberService` layer using constructor injection (`public MemberController(MemberService)`). |
| 4 | Missing `@Valid` and Bean Validation annotations | Unvalidated blank names, bad emails, invalid tiers hitting DB | Added `@Valid`, `@NotBlank`, `@Email`, `@Size`, and `@Pattern(regexp = "STANDARD|PREMIUM")`. |
| 5 | Returned `200 OK` on create and `200 OK` on delete | Wrong HTTP status semantics | `POST` now returns `201 Created` + `Location` header; `DELETE` returns `204 No Content`. |
| 6 | `List<MemberEntity> getAll()` calling `repo.findAll()` without bounds | Unpaginated table dump risk | Used `Pageable` + `@PageableDefault(size = 10)` returning `Page<MemberResponse>`. |
| 7 | `registerMember` saved without duplicate check or `@Transactional` | Race / unhandled DB `500` on duplicate email | Added `@Transactional`, email normalization, and `existsByEmailIgnoreCase` returning `409 Conflict`. |

---

## 2. Insurance Project (`project/`) Second Module Review (`ClaimController` / `ClaimWorkflowJpaService`)

When scaffolding the Claims & Settlements endpoints from AI boilerplate, these additional issues were caught and fixed in `project/`:
1. **Unbounded enum deserialization returning `500`:** Invalid enum JSON like `"productType": "insurance"` previously triggered a generic `500`. Fixed in `GlobalExceptionHandler.handleUnreadableBody` to return `400 Bad Request` RFC 7807 `ProblemDetail` listing allowed enum values.
2. **Coverage calculation missing `@Transactional(rollbackFor = Exception.class)`:** AI left `approveClaim` without `rollbackFor` on checked `CoverageLimitExceededException`. Added explicit `rollbackFor = Exception.class` so coverage deductions never persist partially on failure.
3. **Missing custom constraint on policy number:** Added `@ValidPolicyNumber` validator (`POL-(HLT|MOT|LIF)-[0-9]{4,}`) to `SubmitClaimRequest`.
