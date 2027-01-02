import Foundation

struct EntityIdentifier: Hashable {
    let rawValue: Any

    static func == (lhs: EntityIdentifier, rhs: EntityIdentifier) -> Bool {
        guard let leftObject = lhs.rawValue as? NSObject, let rightObject = rhs.rawValue as? NSObject else {
            return false
        }
        return leftObject.isEqual(rightObject)
    }

    func hash(into hasher: inout Hasher) {
        guard let object = rawValue as? NSObject else { return }
        hasher.combine(object.hash)
    }
}
