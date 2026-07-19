import Foundation
import Kingfisher

/// Global Kingfisher startup configuration.
enum KingfisherBootstrap {
    static func configure() {
        let configuration = URLSessionConfiguration.ephemeral
        configuration.httpMaximumConnectionsPerHost = 4
        ImageDownloader.default.sessionConfiguration = configuration
    }
}
