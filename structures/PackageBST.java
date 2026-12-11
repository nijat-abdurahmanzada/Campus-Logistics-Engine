package structures;

import java.util.ArrayList;
import java.util.List;
import models.CampusPackage;

public class PackageBST {
    public class Node {
        CampusPackage data;
        Node left;
        Node right;

        public Node(CampusPackage data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    private Node root = null;

    public boolean isEmpty() {
        return root == null;
    }

    public boolean insert(CampusPackage newPackage) {
        if (newPackage == null) {
            throw new IllegalArgumentException("Package cannot be null.");
        }

        Node newNode = new Node(newPackage);

        if (isEmpty()) {
            root = newNode;
            return true;
        }

        Node current = root;

        while (true) {
            if (newPackage.getPackageId() < current.data.getPackageId()) {
                if (current.left == null) {
                    current.left = newNode;
                    return true;
                }

                current = current.left;
            }

            else if (newPackage.getPackageId() > current.data.getPackageId()) {
                if (current.right == null) {
                    current.right = newNode;
                    return true;
                }

                current = current.right;
            }

            else {
                return false;
            }
        }
    }

    public CampusPackage find(int packageId) {
        Node current = root;

        while (current != null) {
            if (packageId < current.data.getPackageId()) {
                current = current.left;
            }

            else if (packageId > current.data.getPackageId()) {
                current = current.right;
            }

            else {
                return current.data;
            }
        }

        return null;
    }

    public CampusPackage findMin() {
        if (isEmpty()) {
            return null;
        }

        Node current = root;

        while (current.left != null) {
            current = current.left;
        }

        return current.data;
    }

    public void inorder() {
        inorderRecursion(root);
    }

    private void inorderRecursion(Node current) {
        if (current == null) {
            return;
        }

        inorderRecursion(current.left);
        System.out.println(current.data.getPackageId());
        inorderRecursion(current.right);
    }

    public List<CampusPackage> getAllInOrder() {
        List<CampusPackage> result = new ArrayList<>();
        collectInOrder(root, result);
        return result;
    }

    private void collectInOrder(Node current, List<CampusPackage> result) {
        if (current == null) {
            return;
        }

        collectInOrder(current.left, result);
        result.add(current.data);
        collectInOrder(current.right, result);
    }

    public boolean delete(int packageId) {
        if (find(packageId) == null) {
            return false;
        }

        root = deleteRecursion(root, packageId);
        return true;
    }

    private Node deleteRecursion(Node current, int packageId) {
        if (current == null) {
            return null;
        }

        if (packageId < current.data.getPackageId()) {
            current.left = deleteRecursion(current.left, packageId);
        }

        else if (packageId > current.data.getPackageId()) {
            current.right = deleteRecursion(current.right, packageId);
        }

        else {
            if (current.left == null) {
                return current.right;
            }

            if (current.right == null) {
                return current.left;
            }

            Node successor = current.right;

            while (successor.left != null) {
                successor = successor.left;
            }

            current.data = successor.data;

            current.right = deleteRecursion(current.right, successor.data.getPackageId());
        }

        return current;
    }
}