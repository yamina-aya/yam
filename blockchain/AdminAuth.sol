// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

contract AdminAuth {
    address public owner;
    bytes32 private usernameHash;
    bytes32 private passwordHash;
    bytes32 public usernameSalt;
    bytes32 public passwordSalt;

    modifier onlyOwner() {
        require(msg.sender == owner, "Only owner");
        _;
    }

    constructor(
        bytes32 initialUsernameHash,
        bytes32 initialPasswordHash,
        bytes32 initialUsernameSalt,
        bytes32 initialPasswordSalt
    ) {
        owner = msg.sender;
        usernameHash = initialUsernameHash;
        passwordHash = initialPasswordHash;
        usernameSalt = initialUsernameSalt;
        passwordSalt = initialPasswordSalt;
    }

    function setAdminHashes(
        bytes32 newUsernameHash,
        bytes32 newPasswordHash,
        bytes32 newUsernameSalt,
        bytes32 newPasswordSalt
    ) external onlyOwner {
        usernameHash = newUsernameHash;
        passwordHash = newPasswordHash;
        usernameSalt = newUsernameSalt;
        passwordSalt = newPasswordSalt;
    }

    function getSalts() external view returns (bytes32, bytes32) {
        return (usernameSalt, passwordSalt);
    }

    function verifyHashes(bytes32 candidateUsernameHash, bytes32 candidatePasswordHash)
        external
        view
        returns (bool)
    {
        return candidateUsernameHash == usernameHash && candidatePasswordHash == passwordHash;
    }
}
