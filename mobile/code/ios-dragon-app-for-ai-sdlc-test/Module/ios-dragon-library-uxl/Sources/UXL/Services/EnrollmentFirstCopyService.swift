//
//  EnrollmentFirstCopyService.swift
//  UXL
//
//  Created by iwang632 on 2025/12/24.
//

import Common
import Foundation

protocol EnrollmentFirstCopyService: Sendable {
    func firstCopyEnrollment(with input: EnrollmentInputForm) -> AsyncThrowingStream<FirstCopyResponseModel, Error>
}

enum EnrollmentFirstCopyError: Error {
    case firstCopyError(String?)
}

struct EnrollmentFirstCopyImplService: EnrollmentFirstCopyService {
    let restSync: RestAsync
    var apiPath: String {
        "/firstcopy/loyl"
    }

    func firstCopyEnrollment(with input: EnrollmentInputForm) -> AsyncThrowingStream<FirstCopyResponseModel, Error> {
        AsyncThrowingStream { continuation in
            Task {
                let result: Result<FirstCopyResponseModel, EAPIError> = await restSync.requestSecurity(method: .POST, path: apiPath, params: nil, body: input.firstCopyPostBody)

                switch result {
                case .success(let copyModel):
                    continuation.yield(copyModel)

                case .failure(let apiError):
                    if case let .httpError(_, data) = apiError,
                       let errorData: Data = data {
                        do {
                            let response = try JSONDecoder().decode(FirstCopyResponseModel.self, from: errorData)
                            continuation.finish(throwing: EnrollmentFirstCopyError.firstCopyError(""))
                        } catch let error {
                            continuation.finish(throwing: EAPIError.decodingFailed(error))
                        }
                    } else {
                        continuation.finish(throwing: apiError)
                    }
                }
                continuation.finish()
            }
        }
    }
}
