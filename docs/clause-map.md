# Clause-to-phase map

Efficient XML Interchange (EXI) Format 1.0 (Second Edition), W3C Recommendation 11 February 2014, together with the EXI Profile, W3C Recommendation 9 September 2014, and Canonical EXI, W3C Recommendation 7 June 2018.

Namespace `https://hiltonroscoe.com/ns/gufo/exi#`. Turtle prefix `exi`.

Pinned copies: `references/REC-exi-20140211.html`, `references/REC-exi-profile-20140909.html`, `references/REC-exi-c14n-20180607.html`.

## Stream

An EXI stream is an abstract individual. It encodes an information set. It aligns with `infoset:InformationSet`. It is not a subclass of that set, of an information item, or of a document information item. An XML document is the markup. The stream is not that markup, so it is not a subclass of an XML document. This ontology does not import an XML ontology and does not align the stream with an XML document. There is no class named Document.

A start-element event aligns with an element information item and is disjoint with it. A start-document event is not aligned with a document information item, and it is disjoint with that item.

## Schema-informed grammars

An element declaration in the structures ontology is a powertype over element information items. It is a `gufo:Type`. It is not an element. A schema-informed element grammar uses `xsdstr:ElementDeclaration` and is disjoint with that powertype and with `infoset:ElementInformationItem`. Neither class is redeclared. A specific declaration is an instance of the powertype and a higher-order type. It is not a subclass of the element information item and it is not an abstract individual. An information item is an instance of the specific declaration.

A type grammar uses `xsdstr:ComplexTypeDefinition` or `xsddt:SimpleTypeDefinition`. It is not a subclass of either. An atomic value is `xsddt:AtomicValue`.

## Profile and canonical form

No axiom of an EXI stream is false of a profile stream or of a canonical EXI stream. Every profile stream is an EXI stream. Every canonical EXI stream is an EXI stream. A profile stream forbids unbounded built-in grammar learning, which the format permits. A canonical EXI stream forbids compression. Where the format would compress, canonical EXI uses pre-compression. The profile recommendation and the canonical recommendation are not second languages. They define the same EXI language as the format recommendation.

## Runs

An encoding run is an event in which a processor writes or reads one stream. A canonicalization run is an event in which a processor selects the canonical stream of one information set. The processor is an object, a kind of functional complex. The processor is not the run, and the run is not the stream.

## How this ontology refers to others

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | The spine and every reasoned module |
| markup | Import | The spine. Publication, formal language, constraint, and alignsWith |
| citation vocabulary | Import of the citation module only | `ontology/references.ttl`. The spine does not import it |
| XML Information Set (Second Edition), 4 February 2004 | Import at `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6` | The dated edition is the modeled edition. Latest version is not a second edition. Information items are not redeclared |
| XSD 1.1 Part 1: Structures, 5 April 2012 | Import of `xsdstr#` at `77beeda9d0cd3df1c685ccb9f5488ac4672c5889` | The bibliographic entry names Structures Second Edition, 28 October 2004. The strings differ, so the citation has no `cit:modeledBy`. The declaration is not redeclared. A grammar is not a subclass of it. `xsdstr#components` disjoints an assertion with `ValidationRun` and does not declare that class. The gate unions that module with `xsdstr#validation` instead of importing the components document |
| XSD 1.1 Part 2: Datatypes, 5 April 2012 | Import at `2d5a1163de507439da746c42cb012625c5a865ce` | The bibliographic entry names Datatypes Second Edition, 28 October 2004. The strings differ, so the citation has no `cit:modeledBy`. Value classes are not redeclared |
| XML 1.0 (Fifth Edition), 26 November 2008, or the latest version | Citation | Not an import. The stream is not an XML document |
| XML 1.1 (Second Edition), 16 August 2006, or the latest version | Citation | Not an import |
| Namespaces in XML 1.0 (Third Edition), 8 December 2009, or the latest version | Citation | Not an import |
| Namespaces in XML 1.1 (Second Edition), 16 August 2006, or the latest version | Citation | Not an import |
| Canonical XML Version 1.1, 2 May 2008 | Citation | Canonical EXI is not that octet sequence. Not an import |
| XML Signature 1.1, 11 April 2013 | Citation | Not an import |
| RFC 2119, June 1999 | Citation | The bibliographic entry says June 1999 |
| RFC 1951, May 1996 | Citation | The compression coding. Not an axiom |
| RFC 3023, January 2001 | Citation | The media-type registration. RFC 7303 is not this edition |
| ISO/IEC 10646, or a later edition | Citation | The text is not pinned locally |
| Unicode | Citation | The entry does not date an edition |
| IEEE 754-2008 | Citation | Float patterns. The text is not pinned locally |
| ISO/IEC 19757-2:2008 RELAX NG | Citation | Informative. Schema-informed grammars use the structures owner |
| EXI Format 1.0 Candidate Recommendation, 8 December 2009 | Citation, recorded | Earlier draft. Not a second language |
| EXI Profile Working Draft, 31 July 2012 | Citation, recorded | Earlier draft. Not a second language |
| EXI Best Practices, Working Draft 19 December 2007 | Citation, recorded | Working Draft in the member list. Not axiomatized |
| EXI Impacts, Working Draft 3 September 2008 | Citation, recorded | Working Draft in the member list. Not axiomatized |
| XQuery | Not used | This repository does not wait on XQuery and does not import it |

## Phases

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/format.ttl`, `ontology/grammars.ttl`, `ontology/profile.ttl`, `ontology/canonical.ttl`, `ontology/alignment.ttl` | The leaf enumeration is `ontology/clauses.ttl` |

Coverage is `ontology/coverage.ttl`.

## Not leaves of this claim

Non-normative appendices G through J of the format recommendation, and the non-normative appendices of the profile and of Canonical EXI, are not leaves. The property-by-property tables of appendix B stay with the infoset. The alignment of the stream and of the events is the leaf. The production-by-production derivation, the event-code bit layout, the DEFLATE coding, and the IEEE 754 float steps are recorded leaves. They name the limit each time.

There is no class named Document.
